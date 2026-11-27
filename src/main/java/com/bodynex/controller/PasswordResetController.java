package com.bodynex.controller;

import com.bodynex.dto.request.ForgotPasswordRequest;
import com.bodynex.dto.request.ResetPasswordRequest;
import com.bodynex.dto.request.VerifyOtpRequest;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.service.PasswordResetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService service;

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Object>> forgot(@Valid @RequestBody ForgotPasswordRequest req) {
        service.requestReset(req);
        return ResponseEntity.ok(new ApiResponse<>(true,
                "If an account exists for that email, a reset code has been sent.", null));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Object>> verify(@Valid @RequestBody VerifyOtpRequest req) {
        service.verifyOtp(req);
        return ResponseEntity.ok(new ApiResponse<>(true, "Code verified", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Object>> reset(@Valid @RequestBody ResetPasswordRequest req) {
        service.resetPassword(req);
        return ResponseEntity.ok(new ApiResponse<>(true, "Password reset successfully", null));
    }
}