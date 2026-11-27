package com.bodynex.entity;

import com.bodynex.entity.enums.SugarContext;
import com.bodynex.entity.enums.SugarStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "blood_sugar_records")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BloodSugarRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "sugar_level", nullable = false)
    private Integer sugarLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SugarContext context;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SugarStatus status;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
