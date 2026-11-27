package com.bodynex.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BmiRequest {
    @NotNull @DecimalMin("50.0")
    private Double heightCm;

    @NotNull @DecimalMin("10.0")
    private Double weightKg;
}
