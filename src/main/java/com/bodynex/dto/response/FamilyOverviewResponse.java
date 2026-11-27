package com.bodynex.dto.response;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FamilyOverviewResponse {
    private int totalMembers;
    private int healthyCount;
    private int attentionCount;
    private int familyScore;
    private String summary;
    private List<FamilyMemberResponse> members;
}