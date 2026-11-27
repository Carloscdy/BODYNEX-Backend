package com.bodynex.controller;

import com.bodynex.dto.request.HealthProfileRequest;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.HealthProfileResponse;
import com.bodynex.service.HealthProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class HealthProfileController {

    private final HealthProfileService healthProfileService;

    @PostMapping
    public ResponseEntity<ApiResponse<HealthProfileResponse>> saveProfile(
            @Valid @RequestBody HealthProfileRequest request, Authentication authentication) {
        HealthProfileResponse data = healthProfileService.saveOrUpdate(authentication.getName(), request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Health profile saved", data));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<HealthProfileResponse>> getProfile(Authentication authentication) {
        HealthProfileResponse data = healthProfileService.getProfile(authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Health profile fetched", data));
    }
}
