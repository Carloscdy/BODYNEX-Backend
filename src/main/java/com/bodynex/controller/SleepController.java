package com.bodynex.controller;

import com.bodynex.dto.request.SleepRequest;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.SleepResponse;
import com.bodynex.service.SleepService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sleep")
@RequiredArgsConstructor
public class SleepController {

    private final SleepService sleepService;

    @PostMapping
    public ResponseEntity<ApiResponse<SleepResponse>> save(
            @Valid @RequestBody SleepRequest request, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Sleep saved", sleepService.save(auth.getName(), request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SleepResponse>>> history(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Sleep history", sleepService.history(auth.getName())));
    }
}