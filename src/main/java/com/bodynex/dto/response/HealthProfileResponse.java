package com.bodynex.dto.response;

import com.bodynex.entity.enums.Gender;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class HealthProfileResponse {
    private Long id;
    private Double heightCm;
    private Double weightKg;
    private Integer age;
    private Gender gender;
    private String bloodGroup;
    private String existingDiseases;
}
