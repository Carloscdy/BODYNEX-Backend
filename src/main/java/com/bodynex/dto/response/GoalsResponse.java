package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GoalsResponse {
    private Double waterGoalL;
    private Double calorieGoal;
    private Integer stepGoal;
    private Double sleepGoalHours;
}