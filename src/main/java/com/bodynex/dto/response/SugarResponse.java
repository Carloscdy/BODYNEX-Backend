package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SugarResponse {
    private Long id;
    private Integer sugarLevel;
    private String context;
    private String status;
    private String recordedAt;
}
