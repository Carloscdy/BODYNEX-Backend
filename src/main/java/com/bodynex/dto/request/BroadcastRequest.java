package com.bodynex.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BroadcastRequest {
    @NotBlank private String title;
    @NotBlank private String message;
    /** ALL, HIGH_BMI, ABNORMAL_BP, INACTIVE */
    private String audience;
}
