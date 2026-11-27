package com.bodynex.dto.request;

import com.bodynex.entity.enums.Mood;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class DailyTrackingRequest {
    @NotNull
    private LocalDate trackDate;      // the day being saved (yyyy-MM-dd)

    private Double waterIntakeL;      // e.g. 2.0
    private Integer mealsCount;       // e.g. 2
    private Integer workoutMinutes;   // e.g. 30
    private Mood mood;                // HAPPY | GOOD | NEUTRAL | SAD | STRESSED (optional)
    private String symptoms;          // free text (optional)
}
