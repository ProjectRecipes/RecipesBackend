package rs.recipes.projectrecipesbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.domain.VerificationToken;
import rs.recipes.projectrecipesbackend.domain.enums.Role;
import rs.recipes.projectrecipesbackend.domain.enums.TokenType;
import rs.recipes.projectrecipesbackend.dto.RegisterRequest;
import rs.recipes.projectrecipesbackend.dto.ResetPasswordRequest;
import rs.recipes.projectrecipesbackend.repository.UserRepository;
import rs.recipes.projectrecipesbackend.repository.VerificationTokenRepository;
import rs.recipes.projectrecipesbackend.dto.ChangePasswordRequest;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private static final long ACTIVATION_TOKEN_HOURS = 24;
    private static final long PASSWORD_RESET_TOKEN_HOURS = 1;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VerificationTokenRepository tokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Transactional
    public void register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match.");
        }

        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username is already taken.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered.");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        user.setEnabled(false);
        userRepository.save(user);

        sendNewActivationToken(user);
    }

    @Transactional
    public void activate(String tokenValue) {
        VerificationToken token = tokenRepository.findByTokenAndType(tokenValue, TokenType.ACTIVATION);
        if (token == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Activation link is invalid or has already been used.");
        }
        if (token.isExpired()) {
            throw new ResponseStatusException(HttpStatus.GONE, "Activation link has expired. Request a new one.");
        }

        token.getUser().setEnabled(true);
        tokenRepository.delete(token); // a link can be used only once
    }

    @Transactional
    public void resendActivation(String email) {
        User user = userRepository.findByEmail(email.trim().toLowerCase());
        if (user == null || user.isEnabled()) {
            return;
        }
        tokenRepository.deleteByUserAndType(user, TokenType.ACTIVATION);
        sendNewActivationToken(user);
    }

    @Transactional(readOnly = true)
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsernameIgnoreCase(username.trim());
    }

    @Transactional(readOnly = true)
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmailIgnoreCase(email.trim());
    }

    private void sendNewActivationToken(User user) {
        VerificationToken token = createToken(user, TokenType.ACTIVATION, ACTIVATION_TOKEN_HOURS);
        emailService.sendActivationEmail(user.getEmail(), user.getUsername(), token.getToken());
    }

    private VerificationToken createToken(User user, TokenType type, long validHours) {
        VerificationToken token = new VerificationToken();
        token.setToken(UUID.randomUUID().toString());
        token.setType(type);
        token.setUser(user);
        token.setExpiresAt(LocalDateTime.now().plusHours(validHours));
        return tokenRepository.save(token);
    }

    @Transactional
    public User changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match.");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must be different from the current one.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        return user;
    }

    /** Always ends the same way, so nobody can find out which emails are registered. */
    @Transactional
    public void forgotPassword(String email) {
        User user = userRepository.findByEmail(email.trim().toLowerCase());
        if (user == null || !user.isEnabled()) {
            return;
        }
        tokenRepository.deleteByUserAndType(user, TokenType.PASSWORD_RESET);
        VerificationToken token = createToken(user, TokenType.PASSWORD_RESET, PASSWORD_RESET_TOKEN_HOURS);
        emailService.sendPasswordResetEmail(user.getEmail(), user.getUsername(), token.getToken());
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match.");
        }

        VerificationToken token = tokenRepository.findByTokenAndType(request.getToken(), TokenType.PASSWORD_RESET);
        if (token == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reset link is invalid or has already been used.");
        }
        if (token.isExpired()) {
            throw new ResponseStatusException(HttpStatus.GONE, "Reset link has expired. Request a new one.");
        }

        token.getUser().setPassword(passwordEncoder.encode(request.getNewPassword())); // also logs out all old JWTs
        tokenRepository.delete(token);
    }
}