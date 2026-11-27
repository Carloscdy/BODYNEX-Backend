package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AdminReportRowResponse {
    private Long userId;
    private String userName;
    private String userEmail;
    private String joinedAt;
    private boolean profileComplete;
    private int recordCount;      // how much health data they have
    private String lastActivity;  // most recent record timestamp
}