package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SleepResponse {
    private Long id;
    private String sleepDate;
    private String sleepStart;
    private String sleepEnd;
    private Integer totalMinutes;
    private Integer deepSleepMinutes;
    private Integer lightSleepMinutes;
    private Integer remSleepMinutes;
    private Integer awakeMinutes;
    private Integer sleepScore;
    private String quality;
    private String source;
}
