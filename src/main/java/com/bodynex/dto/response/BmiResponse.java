package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BmiResponse {
    private Long id;
    private Double heightCm;
    private Double weightKg;
    private Double bmiValue;
    private String category;
    private String recordDate;
}
