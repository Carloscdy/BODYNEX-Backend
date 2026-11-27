package com.bodynex.service;

import com.bodynex.dto.request.GoogleAuthRequest;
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
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GoogleAuthService {

    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    @Value("${bodynex.google.client-id}")
    private String googleClientId;

    public AuthResponse loginWithGoogle(GoogleAuthRequest req) {
        GoogleIdToken.Payload payload = verify(req.getIdToken());

        String email = payload.getEmail();
        String name = (String) payload.get("name");

        if (email == null || email.isBlank()) {
            throw new BadRequestException("Google account has no email address");
        }
        email = email.toLowerCase();

        User user = userRepository.findByEmail(email).orElse(null);

           // Blocked accounts cannot sign in through Google either
        if (user != null && user.getStatus() == AccountStatus.BLOCKED) {
            throw new BadRequestException(
                    "Your account has been blocked by an administrator. Please contact support.");
        }

        if (user == null) {
            // First Google sign-in — create the account
            user = User.builder()
                    .fullName(name == null ? email.split("@")[0] : name)
                    .email(email)
                    // random hash — this account can never be logged into with a password
                    .passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .authProvider(AuthProvider.GOOGLE)
                    .role(Role.USER)
                    .status(AccountStatus.ACTIVE)
                    .emailVerified(true)
                    .build();
            userRepository.save(user);

        } else if (user.getAuthProvider() == AuthProvider.LOCAL) {
            // Same email already registered with a password — link them
            user.setAuthProvider(AuthProvider.GOOGLE);
            user.setEmailVerified(true);
            userRepository.save(user);
        }

        UserDetails details = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(details);
        boolean profileComplete = healthProfileRepository.findByUserId(user.getId()).isPresent();

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .profileComplete(profileComplete)
                .build();
    }

    private GoogleIdToken.Payload verify(String idTokenString) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken == null) {
                throw new BadRequestException("Invalid Google token");
            }
            return idToken.getPayload();
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("Could not verify Google account: " + e.getMessage());
        }
    }
}
