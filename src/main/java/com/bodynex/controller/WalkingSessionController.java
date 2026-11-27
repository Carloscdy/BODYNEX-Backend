package com.bodynex.controller;

import com.bodynex.dto.request.WalkingSessionRequest;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.WalkingSessionResponse;
import com.bodynex.service.WalkingSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/walking")
@RequiredArgsConstructor
public class WalkingSessionController {

    private final WalkingSessionService service;

    @PostMapping
    public ResponseEntity<ApiResponse<WalkingSessionResponse>> save(
            @RequestBody WalkingSessionRequest req, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Walk saved", service.save(auth.getName(), req)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WalkingSessionResponse>>> history(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "History", service.history(auth.getName())));
    }
}
