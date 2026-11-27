package com.bodynex.dto.response;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskPredictionResponse {
    private int riskScore;              // 0–100 overall
    private String riskLevel;           // LOW | MODERATE | HIGH
    private String headline;            // "Low Risk"
    private String summary;             // one-line summary
    private List<RiskFactorDto> factors;
    private List<String> recommendations; // top overall tips (2–3)
}