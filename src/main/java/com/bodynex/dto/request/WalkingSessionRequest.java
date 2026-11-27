package com.bodynex.dto.request;

import lombok.Data;

@Data
public class WalkingSessionRequest {
    private Integer durationSeconds;
    private Integer steps;
    private Double distanceKm;
    private Double caloriesBurned;
    private String routePolyline;   // optional encoded path
}