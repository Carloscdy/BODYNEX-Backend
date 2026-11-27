package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskFactorDto {
    private String name;            // "Blood Pressure"
    private int score;              // 0–100 (higher = worse)
    private String status;          // GOOD | MODERATE | HIGH
    private String recommendation;  // 2–3 line tailored text
    private boolean hasData;        // false if user never logged this
}