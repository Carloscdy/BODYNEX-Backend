package com.bodynex.entity;

import com.bodynex.entity.enums.ReminderType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "reminders")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String title;              // ADDED — table requires it

    @Column
    private String description;        // ADDED

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReminderType type;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "interval_hours")
    private Integer intervalHours;

    @Column(name = "hour_of_day")
    private Integer hour;

    @Column(name = "minute_of_hour")
    private Integer minute;

    @Column(name = "days_csv")
    private String daysCsv;

    // Your table also has is_active — mirror enabled into it to be safe
    @Column(name = "is_active")
    private Boolean isActive;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}