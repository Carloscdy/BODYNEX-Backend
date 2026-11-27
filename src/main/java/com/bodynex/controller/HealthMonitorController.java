package com.bodynex.controller;

import com.bodynex.dto.request.BpRequest;
import com.bodynex.dto.request.SugarRequest;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.BpResponse;
import com.bodynex.dto.response.SugarResponse;
import com.bodynex.service.HealthMonitorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthMonitorController {

    private final HealthMonitorService service;

    @PostMapping("/bp")
    public ResponseEntity<ApiResponse<BpResponse>> saveBp(
            @Valid @RequestBody BpRequest request, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "BP saved", service.saveBp(auth.getName(), request)));
    }

    @GetMapping("/bp")
    public ResponseEntity<ApiResponse<List<BpResponse>>> bpHistory(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "BP history", service.bpHistory(auth.getName())));
    }

    @PostMapping("/sugar")
    public ResponseEntity<ApiResponse<SugarResponse>> saveSugar(
            @Valid @RequestBody SugarRequest request, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Sugar saved", service.saveSugar(auth.getName(), request)));
    }

    @GetMapping("/sugar")
    public ResponseEntity<ApiResponse<List<SugarResponse>>> sugarHistory(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Sugar history", service.sugarHistory(auth.getName())));
    }
}
