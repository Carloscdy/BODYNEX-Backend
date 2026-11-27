package com.bodynex.controller;

import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.DashboardResponse;
import com.bodynex.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard(Authentication authentication) {
        DashboardResponse data = dashboardService.getDashboard(authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Dashboard loaded", data));
    }
}
