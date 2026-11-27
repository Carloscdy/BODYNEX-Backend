package com.bodynex.dto.request;

import com.bodynex.entity.enums.SugarContext;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SugarRequest {
    @NotNull @Min(30) @Max(600)
    private Integer sugarLevel;

    @NotNull
    private SugarContext context; // FASTING | RANDOM | POST_PRANDIAL
}