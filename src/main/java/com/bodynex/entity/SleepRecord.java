package com.bodynex.entity;

import com.bodynex.entity.enums.SleepQuality;
import com.bodynex.entity.enums.SleepSource;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "sleep_records")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SleepRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "sleep_date", nullable = false)
    private LocalDate sleepDate;

    @Column(name = "sleep_start", nullable = false)
    private LocalDateTime sleepStart;

    @Column(name = "sleep_end", nullable = false)
    private LocalDateTime sleepEnd;

    @Column(name = "total_minutes", nullable = false)
    private Integer totalMinutes;

    @Column(name = "deep_sleep_minutes", nullable = false)
    private Integer deepSleepMinutes;

    @Column(name = "light_sleep_minutes", nullable = false)
    private Integer lightSleepMinutes;

    @Column(name = "rem_sleep_minutes", nullable = false)
    private Integer remSleepMinutes;

    @Column(name = "awake_minutes", nullable = false)
    private Integer awakeMinutes;

    @Column(name = "sleep_score", nullable = false)
    private Integer sleepScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SleepQuality quality;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SleepSource source;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}