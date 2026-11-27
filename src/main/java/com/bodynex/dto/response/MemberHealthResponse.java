package com.bodynex.dto.response;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MemberHealthResponse {
    private String fullName;
    private String profileImage;
    private Integer age;
    private String gender;
    private String bloodGroup;

    private Integer healthScore;
    private String healthStatus;

    private Double bmiValue;
    private String bmiCategory;
    private Double weightKg;
    private Double heightCm;

    private Double waterIntakeL;
    private Double waterGoalL;
    private Integer sleepMinutes;
    private String sleepQuality;

    private Integer bloodPressureSystolic;
    private Integer bloodPressureDiastolic;
    private String bloodPressureStatus;

    // For charts (oldest -> newest)
    private List<Double> weightHistory;
    private List<Double> bmiHistory;
}