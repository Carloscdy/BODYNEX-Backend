package com.bodynex.entity;

import com.bodynex.entity.enums.FamilyStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "family_members")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FamilyMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The head who sent the invite
    @Column(name = "head_user_id", nullable = false)
    private Long headUserId;

    // The invited person's email (may or may not be registered yet)
    @Column(name = "member_email", nullable = false)
    private String memberEmail;

    // Resolved member user id once they register/accept (null while unregistered)
    @Column(name = "member_user_id")
    private Long memberUserId;

    // Relation label the head assigns: Father, Mother, Brother...
    @Column(name = "relation")
    private String relation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FamilyStatus status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
