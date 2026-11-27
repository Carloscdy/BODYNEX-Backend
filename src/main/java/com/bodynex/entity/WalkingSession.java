package com.bodynex.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "walking_sessions")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WalkingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "steps")
    private Integer steps;

    @Column(name = "distance_km")
    private Double distanceKm;

    @Column(name = "calories_burned")
    private Double caloriesBurned;

    @Column(name = "route_polyline", columnDefinition = "TEXT")
    private String routePolyline;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}