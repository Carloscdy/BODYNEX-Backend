package com.bodynex.service;

import com.bodynex.dto.response.AdminRiskRowResponse;
import com.bodynex.dto.response.AdminStatsResponse;
import com.bodynex.dto.response.AdminUserResponse;
import com.bodynex.entity.User;
import com.bodynex.entity.enums.AccountStatus;
import com.bodynex.entity.enums.Role;
import com.bodynex.exception.ResourceNotFoundException;
import com.bodynex.repository.NotificationRepository;
import com.bodynex.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Aggregate numbers for the admin dashboard. Reports and risk are COMPUTED live
 * (same engines the Risk and Reports tabs use) rather than read from tables that
 * are never written to.
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final AdminInsightService adminInsightService;

    public AdminStatsResponse getStats() {
        List<User> allUsers = userRepository.findAll();

        long totalUsers = allUsers.stream()
                .filter(u -> u.getRole() == Role.USER)
                .count();

        long alertsSent = notificationRepository.findAll().stream()
                .filter(n -> "ADMIN".equals(n.getSenderRole()))
                .count();

        // Reports + risk computed live from health data
        List<AdminRiskRowResponse> riskRows = adminInsightService.allRiskPredictions();

        long highRisk = riskRows.stream()
                .filter(r -> "HIGH".equalsIgnoreCase(r.getRiskLevel()))
                .count();

        long totalReports = adminInsightService.reportOverview().stream()
                .filter(r -> r.getRecordCount() > 0)
                .count();

        // ---- User growth by month ----
        Map<String, Long> byMonth = new TreeMap<>();
        DateTimeFormatter ym = DateTimeFormatter.ofPattern("yyyy-MM");
        for (User u : allUsers) {
            if (u.getRole() != Role.USER || u.getCreatedAt() == null) continue;
            byMonth.merge(u.getCreatedAt().format(ym), 1L, Long::sum);
        }
        List<AdminStatsResponse.MonthCount> growth = new ArrayList<>();
        byMonth.forEach((month, count) ->
                growth.add(AdminStatsResponse.MonthCount.builder()
                        .month(month).count(count).build()));

        // ---- Health distribution (green=LOW risk, amber=MODERATE, red=HIGH) ----
        long distHigh = riskRows.stream().filter(r -> "LOW".equalsIgnoreCase(r.getRiskLevel())).count();
        long distMed  = riskRows.stream().filter(r -> "MODERATE".equalsIgnoreCase(r.getRiskLevel())).count();
        long distLow  = riskRows.stream().filter(r -> "HIGH".equalsIgnoreCase(r.getRiskLevel())).count();

        // ---- Recent activity ----
        List<AdminStatsResponse.ActivityItem> activity = new ArrayList<>();

        allUsers.stream()
                .filter(u -> u.getRole() == Role.USER && u.getCreatedAt() != null)
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(4)
                .forEach(u -> activity.add(AdminStatsResponse.ActivityItem.builder()
                        .title("New user registered: " + u.getFullName())
                        .type("USER")
                        .timestamp(u.getCreatedAt().toString())
                        .build()));

        notificationRepository.findAll().stream()
                .filter(n -> "ADMIN".equals(n.getSenderRole()) && n.getSentAt() != null)
                .sorted((a, b) -> b.getSentAt().compareTo(a.getSentAt()))
                .limit(6)
                .forEach(n -> activity.add(AdminStatsResponse.ActivityItem.builder()
                        .title(n.getTitle())
                        .type("ALERT")
                        .timestamp(n.getSentAt().toString())
                        .build()));

        riskRows.stream()
                .filter(r -> "HIGH".equalsIgnoreCase(r.getRiskLevel()))
                .limit(3)
                .forEach(r -> activity.add(AdminStatsResponse.ActivityItem.builder()
                        .title("High risk detected: " + r.getUserName())
                        .type("RISK")
                        .timestamp(LocalDateTime.now().toString())
                        .build()));

        activity.sort((a, b) -> {
            if (a.getTimestamp() == null) return 1;
            if (b.getTimestamp() == null) return -1;
            return b.getTimestamp().compareTo(a.getTimestamp());
        });
        List<AdminStatsResponse.ActivityItem> topActivity =
                activity.size() > 8 ? activity.subList(0, 8) : activity;

        return AdminStatsResponse.builder()
                .totalUsers(totalUsers)
                .totalReports(totalReports)
                .alertsSent(alertsSent)
                .highRiskUsers(highRisk)
                .userGrowth(growth)
                .healthDistribution(AdminStatsResponse.HealthDistribution.builder()
                        .high(distHigh).medium(distMed).low(distLow).build())
                .recentActivity(topActivity)
                .build();
    }

    public List<AdminUserResponse> getUsers() {
        List<AdminUserResponse> list = new ArrayList<>();
        for (User u : userRepository.findByRoleOrderByCreatedAtDesc(Role.USER)) {
            list.add(toDto(u));
        }
        return list;
    }

    public AdminUserResponse toggleStatus(Long userId) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        u.setStatus(u.getStatus() == AccountStatus.ACTIVE ? AccountStatus.BLOCKED : AccountStatus.ACTIVE);
        userRepository.save(u);
        return toDto(u);
    }

    private AdminUserResponse toDto(User u) {
        return AdminUserResponse.builder()
                .id(u.getId())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .role(u.getRole().name())
                .status(u.getStatus().name())
                .createdAt(u.getCreatedAt() != null ? u.getCreatedAt().toLocalDate().toString() : null)
                .build();
    }
}