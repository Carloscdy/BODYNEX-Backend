package com.bodynex.controller;

import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.FullReportResponse;
import com.bodynex.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public ResponseEntity<ApiResponse<FullReportResponse>> getReport(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Report generated", reportService.getReport(auth.getName())));
    }
}