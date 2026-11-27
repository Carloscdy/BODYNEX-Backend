package com.bodynex.dto.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String fullName;
    private Double heightCm;
    private Double weightKg;
    private Integer age;
    private String gender;          // MALE / FEMALE / OTHER
    private String bloodGroup;
    private String existingDiseases;
}
