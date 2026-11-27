package com.bodynex.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BpRequest {
    @NotNull @Min(70) @Max(250)
    private Integer systolic;

    @NotNull @Min(40) @Max(150)
    private Integer diastolic;

    private Integer pulse; // optional
}