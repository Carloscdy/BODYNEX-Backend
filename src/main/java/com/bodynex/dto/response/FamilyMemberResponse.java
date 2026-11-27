package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FamilyMemberResponse {
    private Long id;              // family link id
    private String email;
    private String profileImage;
    private String relation;
    private String status;        // PENDING / ACCEPTED / DECLINED
    private String fullName;      // resolved if registered
    private Integer age;
    private String gender;
    private Double bmiValue;
    private String bmiCategory;
    private Integer healthScore;
    private String healthStatus;  // Healthy / Needs Attention
    private boolean registered;   // is the invited email a real user
}
