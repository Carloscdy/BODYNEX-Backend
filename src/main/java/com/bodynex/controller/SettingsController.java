package com.bodynex.controller;

import com.bodynex.dto.request.GoalsRequest;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.GoalsResponse;
import com.bodynex.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final SettingsService service;

    @GetMapping("/goals")
    public ResponseEntity<ApiResponse<GoalsResponse>> getGoals(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Goals", service.getGoals(auth.getName())));
    }

    @PutMapping("/goals")
    public ResponseEntity<ApiResponse<GoalsResponse>> updateGoals(
            @RequestBody GoalsRequest req, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Goals updated",
                service.updateGoals(auth.getName(), req)));
    }

    @DeleteMapping("/account")
    public ResponseEntity<ApiResponse<Object>> deleteAccount(Authentication auth) {
        service.deleteAccount(auth.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Account deleted", null));
    }
}
