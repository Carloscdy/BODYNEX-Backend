package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AccountResponse {
    private Long id;
    private String fullName;
    private String email;
    private String profileImage;

    private Double heightCm;
    private Double weightKg;
    private Integer age;
    private String gender;
    private String bloodGroup;
    private String existingDiseases;

    private Double bmiValue;
    private String bmiCategory;
    private String memberSince;
}