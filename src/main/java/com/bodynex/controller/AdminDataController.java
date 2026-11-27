package com.bodynex.controller;

import com.bodynex.dto.request.BroadcastRequest;
import com.bodynex.dto.response.*;
import com.bodynex.service.AdminDataService;
import com.bodynex.service.AdminInsightService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminDataController {

    private final AdminDataService service;
    private final AdminInsightService insightService;

    @GetMapping("/health-records")
    public ResponseEntity<ApiResponse<List<AdminHealthRecordResponse>>> healthRecords() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Health records", service.allHealthRecords()));
    }

    @GetMapping("/health-stats")
    public ResponseEntity<ApiResponse<AdminHealthStatsResponse>> healthStats() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Health stats", service.healthStats()));
    }

    @GetMapping("/reminders")
    public ResponseEntity<ApiResponse<List<AdminReminderResponse>>> reminders() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Reminders", service.allReminders()));
    }

    @GetMapping("/reminder-stats")
    public ResponseEntity<ApiResponse<AdminReminderStatsResponse>> reminderStats() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Reminder stats", service.reminderStats()));
    }

    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<List<AdminAlertResponse>>> alerts() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Alerts", service.allAlerts()));
    }

    @PostMapping("/broadcast")
    public ResponseEntity<ApiResponse<Integer>> broadcast(@Valid @RequestBody BroadcastRequest req) {
        int sent = service.broadcast(req);
        return ResponseEntity.ok(new ApiResponse<>(true, "Sent to " + sent + " users", sent));
    }

    @GetMapping("/system-overview")
    public ResponseEntity<ApiResponse<Map<String, Object>>> systemOverview() {
        return ResponseEntity.ok(new ApiResponse<>(true, "System overview", service.systemOverview()));
    }

    @GetMapping("/risk-predictions")
    public ResponseEntity<ApiResponse<List<AdminRiskRowResponse>>> riskPredictions() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Risk predictions",
                insightService.allRiskPredictions()));
    }

    @GetMapping("/risk-predictions/{userId}")
    public ResponseEntity<ApiResponse<RiskPredictionResponse>> riskForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Risk detail",
                insightService.riskForUser(userId)));
    }

    @GetMapping("/reports")
    public ResponseEntity<ApiResponse<List<AdminReportRowResponse>>> reports() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Report overview",
                insightService.reportOverview()));
    }

    @GetMapping("/reports/{userId}")
    public ResponseEntity<ApiResponse<FullReportResponse>> reportForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Report",
                insightService.reportForUser(userId)));
    }
}
