package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WalkingSessionResponse {
    private Long id;
    private String startTime;
    private String endTime;
    private Integer durationSeconds;
    private Integer steps;
    private Double distanceKm;
    private Double caloriesBurned;
    private String routePolyline;
}