package com.bodynex.dto.request;

import lombok.Data;

@Data
public class GoalsRequest {
    private Double waterGoalL;
    private Double calorieGoal;
    private Integer stepGoal;
    private Double sleepGoalHours;
}