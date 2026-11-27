package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DailyTrackingResponse {
    private Long id;
    private String trackDate;
    private Double waterIntakeL;
    private Double waterGoalL;
    private Integer mealsCount;
    private Integer mealsGoal;
    private Integer workoutMinutes;
    private Integer workoutGoalMinutes;
    private String mood;
    private String symptoms;
}