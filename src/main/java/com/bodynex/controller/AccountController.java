package com.bodynex.controller;

import com.bodynex.dto.request.ChangePasswordRequest;
import com.bodynex.dto.request.ProfileImageRequest;
import com.bodynex.dto.request.UpdateProfileRequest;
import com.bodynex.dto.response.AccountResponse;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService service;

    @GetMapping
    public ResponseEntity<ApiResponse<AccountResponse>> me(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Account", service.getAccount(auth.getName())));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<AccountResponse>> update(
            @RequestBody UpdateProfileRequest req, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Profile updated",
                service.updateProfile(auth.getName(), req)));
    }

    @PostMapping("/image")
    public ResponseEntity<ApiResponse<AccountResponse>> uploadImage(
            @RequestBody ProfileImageRequest req, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Photo updated",
                service.updateImage(auth.getName(), req)));
    }

    @DeleteMapping("/image")
    public ResponseEntity<ApiResponse<AccountResponse>> removeImage(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Photo removed",
                service.removeImage(auth.getName())));
    }

    @PostMapping("/password")
    public ResponseEntity<ApiResponse<Object>> changePassword(
            @Valid @RequestBody ChangePasswordRequest req, Authentication auth) {
        service.changePassword(auth.getName(), req);
        return ResponseEntity.ok(new ApiResponse<>(true, "Password changed", null));
    }
}