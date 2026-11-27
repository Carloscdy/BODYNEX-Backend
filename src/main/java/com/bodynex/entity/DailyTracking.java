package com.bodynex.entity;

import com.bodynex.entity.enums.Mood;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_tracking")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DailyTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "track_date", nullable = false)
    private LocalDate trackDate;

    @Column(name = "water_intake_l", nullable = false)
    private Double waterIntakeL;

    @Column(name = "water_goal_l", nullable = false)
    private Double waterGoalL;

    @Column(name = "meals_count", nullable = false)
    private Integer mealsCount;

    @Column(name = "meals_goal", nullable = false)
    private Integer mealsGoal;

    @Column(name = "workout_minutes", nullable = false)
    private Integer workoutMinutes;

    @Column(name = "workout_goal_minutes", nullable = false)
    private Integer workoutGoalMinutes;

    @Enumerated(EnumType.STRING)
    private Mood mood;

    @Column(length = 500)
    private String symptoms;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
