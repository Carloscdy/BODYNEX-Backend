package com.bodynex.dto.response;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AdminStatsResponse {
    private long totalUsers;
    private long totalReports;
    private long alertsSent;
    private long highRiskUsers;
    private List<MonthCount> userGrowth;
    private HealthDistribution healthDistribution;
    private List<ActivityItem> recentActivity;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class MonthCount {
        private String month;   // "2026-06"
        private long count;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class HealthDistribution {
        private long high;      // derived from LOW risk
        private long medium;    // from MODERATE risk
        private long low;       // from HIGH risk
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ActivityItem {
        private String title;
        private String type;        // USER | REPORT | ALERT | RISK
        private String timestamp;   // ISO-8601
    }
}
