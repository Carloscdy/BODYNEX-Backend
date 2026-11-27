package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AdminHealthStatsResponse {
    private long totalBmiRecords;
    private long totalBpRecords;
    private long totalSleepRecords;
    private long totalWalkingSessions;

    private Double averageBmi;
    private long underweightCount;
    private long normalCount;
    private long overweightCount;
    private long obeseCount;

    private long abnormalBpCount;
    private Double averageSleepHours;
    private long totalStepsAllUsers;
}