package com.bodynex.dto.request;

import com.bodynex.entity.enums.Gender;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HealthProfileRequest {
    @NotNull @DecimalMin("50.0")
    private Double heightCm;

    @NotNull @DecimalMin("10.0")
    private Double weightKg;

    @NotNull @Min(1)
    private Integer age;

    @NotNull
    private Gender gender;

    private String bloodGroup;
    private String existingDiseases;
}
