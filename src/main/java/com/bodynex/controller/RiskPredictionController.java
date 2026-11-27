package com.bodynex.controller;

import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.RiskPredictionResponse;
import com.bodynex.service.RiskPredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risk")
@RequiredArgsConstructor
public class RiskPredictionController {

    private final RiskPredictionService service;

    @GetMapping
    public ResponseEntity<ApiResponse<RiskPredictionResponse>> predict(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Risk computed", service.predict(auth.getName())));
    }
}