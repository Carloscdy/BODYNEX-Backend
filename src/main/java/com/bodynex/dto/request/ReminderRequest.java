package com.bodynex.dto.request;

import com.bodynex.entity.enums.ReminderType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReminderRequest {
    @NotNull
    private ReminderType type;
    private boolean enabled = true;
    private Integer intervalHours; // for WATER, SCREEN_BREAK
    private Integer hour;          // for MEDICINE, WALK, SLEEP
    private Integer minute;
    private String daysCsv;        // "1,2,3" or null
}
