package rs.recipes.projectrecipesbackend.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.dto.*;
import rs.recipes.projectrecipesbackend.service.AuthService;
import rs.recipes.projectrecipesbackend.util.TokenUtils;
import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthenticationController {

    @Autowired
    private TokenUtils tokenUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<UserTokenState> createAuthenticationToken(
            @RequestBody JwtAuthenticationRequest authenticationRequest, HttpServletResponse response) {

        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                authenticationRequest.getUsername(), authenticationRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = (User) authentication.getPrincipal();
        String jwt = tokenUtils.generateToken(user);
        int expiresIn = tokenUtils.getExpiredIn();

        return ResponseEntity.ok(new UserTokenState(jwt, expiresIn, user.getUsername(), user.getRole().name()));  // CHANGED
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Registration successful. Check your email to activate your account."));
    }

    @PostMapping("/activate")
    public ResponseEntity<Map<String, String>> activate(@RequestParam String token) {
        authService.activate(token);
        return ResponseEntity.ok(Map.of("message", "Account activated. You can now log in."));
    }

    @PostMapping("/resend-activation")
    public ResponseEntity<Map<String, String>> resendActivation(@Valid @RequestBody ResendActivationRequest request) {
        authService.resendActivation(request.getEmail());
        return ResponseEntity.ok(Map.of("message", "If the account exists and is not active, a new activation email has been sent."));
    }

    @GetMapping("/check-username")
    public ResponseEntity<AvailabilityResponse> checkUsername(@RequestParam String username) {
        return ResponseEntity.ok(new AvailabilityResponse(authService.isUsernameAvailable(username)));
    }

    @GetMapping("/check-email")
    public ResponseEntity<AvailabilityResponse> checkEmail(@RequestParam String email) {
        return ResponseEntity.ok(new AvailabilityResponse(authService.isEmailAvailable(email)));
    }

    @PostMapping("/change-password")
    public ResponseEntity<UserTokenState> changePassword(@AuthenticationPrincipal User currentUser,
                                                         @Valid @RequestBody ChangePasswordRequest request) {
        User user = authService.changePassword(currentUser.getId(), request);
        String jwt = tokenUtils.generateToken(user);
        return ResponseEntity.ok(new UserTokenState(jwt, tokenUtils.getExpiredIn(), user.getUsername(), user.getRole().name()));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok(Map.of("message", "If an account with that email exists, a password reset link has been sent."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(Map.of("message", "Password has been reset. You can now log in."));
    }
}