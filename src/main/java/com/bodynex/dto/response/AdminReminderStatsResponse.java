package com.bodynex.dto.response;

import lombok.*;
import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AdminReminderStatsResponse {
    private long totalReminders;
    private long activeReminders;
    private long inactiveReminders;
    private Map<String, Long> byType;
    private long usersWithReminders;
}