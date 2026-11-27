package com.bodynex.controller;

import com.bodynex.dto.request.ChangePasswordRequest;
import com.bodynex.dto.request.FcmTokenRequest;
import com.bodynex.dto.request.LoginRequest;
import com.bodynex.dto.request.RegisterRequest;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.AuthResponse;
import com.bodynex.security.JwtService;
import com.bodynex.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse data = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Account created successfully", data));
    }

    /** One-time bootstrap endpoint to create an ADMIN account. Supply header X-BOOTSTRAP-TOKEN equals configured app.bootstrap.token. */
    @PostMapping("/bootstrap-admin")
    public ResponseEntity<ApiResponse<AuthResponse>> bootstrapAdmin(
            @Valid @RequestBody RegisterRequest request,
            @RequestHeader("X-BOOTSTRAP-TOKEN") String token) {
        AuthResponse data = authService.bootstrapAdmin(request, token);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Admin account created successfully", data));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse data = authService.login(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Login successful", data));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Object>> changePassword(
            @Valid @RequestBody ChangePasswordRequest req,
            Principal principal) {
        authService.changePassword(principal.getName(), req.getCurrentPassword(), req.getNewPassword());
        return ResponseEntity.ok(new ApiResponse<>(true, "Password updated successfully", null));
    }

    /**
     * Reads the user's email straight from the JWT in the Authorization header,
     * so it never depends on Spring's security context (which is why it can't 403).
     */
@PostMapping("/fcm-token")
    public ResponseEntity<ApiResponse<Object>> registerFcmToken(
            @RequestBody FcmTokenRequest req,
            HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");
        System.out.println("FCM endpoint hit. Auth header = " + authHeader);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("FCM: header missing or not Bearer");
            return ResponseEntity.status(401)
                    .body(new ApiResponse<>(false, "No token", null));
        }

        String email;
        try {
            email = jwtService.extractUsername(authHeader.substring(7));
            System.out.println("FCM: decoded email = " + email);
        } catch (Exception e) {
            System.out.println("FCM: token decode FAILED = " + e.getMessage());
            return ResponseEntity.status(401)
                    .body(new ApiResponse<>(false, "Invalid token", null));
        }

        authService.saveFcmToken(email, req.getFcmToken());
        return ResponseEntity.ok(new ApiResponse<>(true, "Token registered", null));
    }
}