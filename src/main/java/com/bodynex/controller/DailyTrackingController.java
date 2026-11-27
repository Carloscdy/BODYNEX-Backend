package com.bodynex.controller;

import com.bodynex.dto.request.DailyTrackingRequest;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.DailyTrackingResponse;
import com.bodynex.service.DailyTrackingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
public class DailyTrackingController {

    private final DailyTrackingService service;

    // Save/update a given day
    @PostMapping
    public ResponseEntity<ApiResponse<DailyTrackingResponse>> save(
            @Valid @RequestBody DailyTrackingRequest request, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Tracking saved",
                service.saveOrUpdate(auth.getName(), request)));
    }

    // Read a given day (defaults to today if no date passed)
    @GetMapping
    public ResponseEntity<ApiResponse<DailyTrackingResponse>> getByDate(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication auth) {
        LocalDate d = (date == null) ? LocalDate.now() : date;
        return ResponseEntity.ok(new ApiResponse<>(true, "Tracking fetched",
                service.getByDate(auth.getName(), d)));
    }
}