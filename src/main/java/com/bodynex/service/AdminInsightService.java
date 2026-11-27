package com.bodynex.service;

import com.bodynex.dto.response.*;
import com.bodynex.entity.User;
import com.bodynex.entity.enums.AccountStatus;
import com.bodynex.entity.enums.Role;
import com.bodynex.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminInsightService {

    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final BmiRecordRepository bmiRecordRepository;
    private final BloodPressureRecordRepository bpRepository;
    private final BloodSugarRecordRepository sugarRepository;
    private final SleepRecordRepository sleepRepository;
    private final WalkingSessionRepository walkingRepository;

    private final RiskPredictionService riskPredictionService;
    private final ReportService reportService;

    private List<User> normalUsers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.USER)
                .collect(Collectors.toList());
    }

    // ==================== RISK PREDICTIONS ====================

    /** Runs the same risk engine the app uses, for every user, ranked worst first. */
    public List<AdminRiskRowResponse> allRiskPredictions() {
        List<AdminRiskRowResponse> out = new ArrayList<>();

        for (User u : normalUsers()) {
            try {
                RiskPredictionResponse r = riskPredictionService.predict(u.getEmail());

                String topFactor = r.getFactors() == null ? null : r.getFactors().stream()
                        .filter(RiskFactorDto::isHasData)
                        .max(Comparator.comparingInt(RiskFactorDto::getScore))
                        .map(RiskFactorDto::getName)
                        .orElse(null);

                boolean hasData = r.getFactors() != null
                        && r.getFactors().stream().anyMatch(RiskFactorDto::isHasData);

                out.add(AdminRiskRowResponse.builder()
                        .userId(u.getId())
                        .userName(u.getFullName())
                        .userEmail(u.getEmail())
                        .riskScore(r.getRiskScore())
                        .riskLevel(r.getRiskLevel())
                        .headline(r.getHeadline())
                        .topFactor(topFactor)
                        .hasAnyData(hasData)
                        .build());
            } catch (Exception ignored) {
                // a user with no data at all shouldn't break the whole list
            }
        }

        out.sort((a, b) -> Integer.compare(b.getRiskScore(), a.getRiskScore()));
        return out;
    }

    /** Full risk breakdown for one user, including every factor. */
    public RiskPredictionResponse riskForUser(Long userId) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new com.bodynex.exception.ResourceNotFoundException("User not found"));
        return riskPredictionService.predict(u.getEmail());
    }

    // ==================== REPORTS ====================

    /** Who has enough data to generate a report, and how much. */
    public List<AdminReportRowResponse> reportOverview() {
        List<AdminReportRowResponse> out = new ArrayList<>();

        for (User u : normalUsers()) {
            Long uid = u.getId();

            int count = 0;
            String last = null;

            var bmis = bmiRecordRepository.findAll().stream()
                    .filter(b -> uid.equals(b.getUserId())).toList();
            count += bmis.size();
            for (var b : bmis) {
                if (b.getRecordDate() != null) {
                    String s = b.getRecordDate().toString();
                    if (last == null || s.compareTo(last) > 0) last = s;
                }
            }

            count += (int) bpRepository.findAll().stream().filter(b -> uid.equals(b.getUserId())).count();
            count += (int) sugarRepository.findAll().stream().filter(b -> uid.equals(b.getUserId())).count();
            count += (int) sleepRepository.findAll().stream().filter(b -> uid.equals(b.getUserId())).count();
            count += (int) walkingRepository.findAll().stream().filter(b -> uid.equals(b.getUserId())).count();

            out.add(AdminReportRowResponse.builder()
                    .userId(uid)
                    .userName(u.getFullName())
                    .userEmail(u.getEmail())
                    .joinedAt(u.getCreatedAt() == null ? null : u.getCreatedAt().toLocalDate().toString())
                    .profileComplete(healthProfileRepository.findByUserId(uid).isPresent())
                    .recordCount(count)
                    .lastActivity(last)
                    .build());
        }

        out.sort((a, b) -> Integer.compare(b.getRecordCount(), a.getRecordCount()));
        return out;
    }

    /** Generates the same full health report the user sees in the app. */
    public FullReportResponse reportForUser(Long userId) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new com.bodynex.exception.ResourceNotFoundException("User not found"));
        return reportService.getReport(u.getEmail());
    }
}