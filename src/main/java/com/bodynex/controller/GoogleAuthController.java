package com.bodynex.controller;

import com.bodynex.dto.request.GoogleAuthRequest;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.AuthResponse;
import com.bodynex.service.GoogleAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class GoogleAuthController {

    private final GoogleAuthService service;

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<AuthResponse>> google(
            @Valid @RequestBody GoogleAuthRequest req) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Signed in with Google",
                service.loginWithGoogle(req)));
    }
}
