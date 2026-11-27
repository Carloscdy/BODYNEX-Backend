package com.bodynex.service;

import com.bodynex.dto.request.LoginRequest;
import com.bodynex.dto.request.RegisterRequest;
import com.bodynex.dto.response.AuthResponse;
import com.bodynex.entity.User;
import com.bodynex.entity.enums.AccountStatus;
import com.bodynex.entity.enums.AuthProvider;
import com.bodynex.entity.enums.Role;
import com.bodynex.exception.BadRequestException;
import com.bodynex.repository.HealthProfileRepository;
import com.bodynex.repository.UserRepository;
import com.bodynex.security.CustomUserDetailsService;
import com.bodynex.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    @Value("${app.bootstrap.token:}")
    private String bootstrapToken;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .authProvider(AuthProvider.LOCAL)
                .role(Role.USER)
                .status(AccountStatus.ACTIVE)
                .emailVerified(false)
                .build();
        userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token).tokenType("Bearer")
                .userId(user.getId()).fullName(user.getFullName()).email(user.getEmail())
                .role(user.getRole().name())
                .profileComplete(false)
                .build();
    }

    /** Create an ADMIN account using a one-time bootstrap token from configuration. */
    public AuthResponse bootstrapAdmin(RegisterRequest request, String token) {
        if (bootstrapToken == null || bootstrapToken.isBlank() || !bootstrapToken.equals(token)) {
            throw new BadRequestException("Invalid bootstrap token");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .authProvider(AuthProvider.LOCAL)
                .role(Role.ADMIN)
                .status(AccountStatus.ACTIVE)
                .emailVerified(true)
                .build();
        userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String tokenStr = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(tokenStr).tokenType("Bearer")
                .userId(user.getId()).fullName(user.getFullName()).email(user.getEmail())
                .role(user.getRole().name())
                .profileComplete(false)
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        // Blocked accounts cannot sign in, even with the correct password
        if (user.getStatus() == AccountStatus.BLOCKED) {
            throw new BadRequestException(
                    "Your account has been blocked by an administrator. Please contact support.");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);
        boolean profileComplete = healthProfileRepository.findByUserId(user.getId()).isPresent();

        return AuthResponse.builder()
                .token(token).tokenType("Bearer")
                .userId(user.getId()).fullName(user.getFullName()).email(user.getEmail())
                .role(user.getRole().name())
                .profileComplete(profileComplete)
                .build();
    }

    /** Verifies the current password with BCrypt, then stores the new one hashed. */
    public void changePassword(String email, String currentPassword, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /** Stores the device's FCM token so the backend can push status-bar notifications to it. */
    public void saveFcmToken(String email, String fcmToken) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null && fcmToken != null && !fcmToken.isBlank()) {
            user.setFcmToken(fcmToken);
            userRepository.save(user);
        }
    }
}