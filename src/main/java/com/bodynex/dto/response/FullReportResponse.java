package com.bodynex.dto.response;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FullReportResponse {
    private String fullName;
    private String generatedAt;      // ISO date-time

    // Risk block
    private int riskScore;
    private String riskLevel;
    private String headline;
    private String summary;

    // Profile snapshot
    private Integer age;
    private String gender;

    // Latest vitals (null if not logged)
    private Double bmiValue;
    private String bmiCategory;
    private String bloodPressure;    // "120/80" or null
    private String bloodPressureStatus;
    private String bloodSugar;       // "90 mg/dL (Fasting)" or null
    private String bloodSugarStatus;
    private Integer sleepMinutes;
    private String sleepQuality;

    // Factor breakdown + recommendations (reused from risk)
    private List<RiskFactorDto> factors;
    private List<String> recommendations;
}