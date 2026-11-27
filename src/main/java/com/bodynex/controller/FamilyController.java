package com.bodynex.controller;

import com.bodynex.dto.request.AlertRequest;
import com.bodynex.dto.request.InviteRequest;
import com.bodynex.dto.response.*;
import com.bodynex.service.FamilyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/family")
@RequiredArgsConstructor
public class FamilyController {

    private final FamilyService service;

    @PostMapping("/invite")
    public ResponseEntity<ApiResponse<FamilyMemberResponse>> invite(
            @Valid @RequestBody InviteRequest req, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Invitation sent", service.invite(auth.getName(), req)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<FamilyOverviewResponse>> myFamily(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Family", service.myFamily(auth.getName())));
    }

    @GetMapping("/invitations")
    public ResponseEntity<ApiResponse<List<FamilyMemberResponse>>> myInvitations(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Invitations", service.myInvitations(auth.getName())));
    }

    @PostMapping("/invitations/{id}/accept")
    public ResponseEntity<ApiResponse<Object>> accept(@PathVariable Long id, Authentication auth) {
        service.accept(auth.getName(), id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Accepted", null));
    }

    @PostMapping("/invitations/{id}/decline")
    public ResponseEntity<ApiResponse<Object>> decline(@PathVariable Long id, Authentication auth) {
        service.decline(auth.getName(), id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Declined", null));
    }

    @GetMapping("/{id}/health")
    public ResponseEntity<ApiResponse<MemberHealthResponse>> memberHealth(
            @PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Member health", service.memberHealth(auth.getName(), id)));
    }

    @PostMapping("/alert")
    public ResponseEntity<ApiResponse<Object>> sendAlert(
            @RequestBody AlertRequest req, Authentication auth) {
        service.sendAlert(auth.getName(), req);
        return ResponseEntity.ok(new ApiResponse<>(true, "Alert sent", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> remove(@PathVariable Long id, Authentication auth) {
        service.removeMember(auth.getName(), id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Removed", null));
    }

    @GetMapping("/notifications")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> notifications(Authentication auth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Notifications", service.myNotifications(auth.getName())));
    }
}