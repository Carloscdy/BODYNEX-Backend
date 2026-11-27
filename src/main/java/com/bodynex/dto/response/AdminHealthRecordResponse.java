package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AdminHealthRecordResponse {
    private Long id;
    private Long userId;
    private String userName;
    private String userEmail;
    private String recordType;   // BMI / BLOOD_PRESSURE / SLEEP / WALKING
    private String value;        // display string
    private String status;       // category / quality / status
    private String recordedAt;
}
