package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DashboardResponse {

    private String greetingName;

    private int healthScore;
    private String healthScoreStatus;

    private Double bmiValue;
    private String bmiCategory;

    private int steps;
    private Double distanceKm;
    private Integer sleepMinutes;
    private Integer sleepScore;
    private String sleepQuality;

    // Blood pressure (latest reading; null if none)
    private Integer bloodPressureSystolic;
    private Integer bloodPressureDiastolic;
    private String bloodPressureStatus;

    private Double waterIntakeL;
    private Double waterGoalL;
    private Double caloriesBurned;
    private Double caloriesGoal;

    private Integer mealsCount;
    private Integer mealsGoal;
    private Integer workoutMinutes;
    private Integer workoutGoalMinutes;
    private String mood;
}