package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BpResponse {
    private Long id;
    private Integer systolic;
    private Integer diastolic;
    private Integer pulse;
    private String status;
    private String recordedAt; // ISO date-time
}
