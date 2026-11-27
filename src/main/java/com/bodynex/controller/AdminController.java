package com.bodynex.controller;

import com.bodynex.dto.response.AdminStatsResponse;
import com.bodynex.dto.response.AdminUserResponse;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> stats() {
        AdminStatsResponse data = adminService.getStats();
        return ResponseEntity.ok(new ApiResponse<>(true, "Stats fetched", data));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<AdminUserResponse>>> users() {
        List<AdminUserResponse> data = adminService.getUsers();
        return ResponseEntity.ok(new ApiResponse<>(true, "Users fetched", data));
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<AdminUserResponse>> toggleStatus(@PathVariable Long id) {
        AdminUserResponse data = adminService.toggleStatus(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Status updated", data));
    }
}
