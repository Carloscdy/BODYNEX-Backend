package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ReminderResponse {
    private Long id;
    private String type;
    private boolean enabled;
    private Integer intervalHours;
    private Integer hour;
    private Integer minute;
    private String daysCsv;
}