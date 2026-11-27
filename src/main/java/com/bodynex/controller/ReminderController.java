package com.bodynex.controller;

import com.bodynex.dto.request.ReminderRequest;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.ReminderResponse;
import com.bodynex.service.ReminderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> list(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Reminders", service.list(auth.getName())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReminderResponse>> create(
            @Valid @RequestBody ReminderRequest req, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Reminder created", service.create(auth.getName(), req)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReminderResponse>> update(
            @PathVariable Long id, @Valid @RequestBody ReminderRequest req, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Reminder updated", service.update(auth.getName(), id, req)));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<ReminderResponse>> toggle(
            @PathVariable Long id, @RequestBody Map<String, Boolean> body, Authentication auth) {
        boolean enabled = body.getOrDefault("enabled", true);
        return ResponseEntity.ok(new ApiResponse<>(true, "Toggled", service.toggle(auth.getName(), id, enabled)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> delete(@PathVariable Long id, Authentication auth) {
        service.delete(auth.getName(), id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Reminder deleted", null));
    }
}
