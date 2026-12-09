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
import rs.recipes.projectrecipesbackend.repository.UserRepository;
import rs.recipes.projectrecipesbackend.repository.VerificationTokenRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private static final long ACTIVATION_TOKEN_HOURS = 24;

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
        VerificationToken token = new VerificationToken();
        token.setToken(UUID.randomUUID().toString());
        token.setType(TokenType.ACTIVATION);
        token.setUser(user);
        token.setExpiresAt(LocalDateTime.now().plusHours(ACTIVATION_TOKEN_HOURS));
        tokenRepository.save(token);

        emailService.sendActivationEmail(user.getEmail(), user.getUsername(), token.getToken());
    }
}