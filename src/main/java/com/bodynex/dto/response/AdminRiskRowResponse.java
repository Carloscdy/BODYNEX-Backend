package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AdminRiskRowResponse {
    private Long userId;
    private String userName;
    private String userEmail;
    private int riskScore;
    private String riskLevel;    // LOW | MODERATE | HIGH
    private String headline;
    private String topFactor;    // worst factor name
    private boolean hasAnyData;
}
