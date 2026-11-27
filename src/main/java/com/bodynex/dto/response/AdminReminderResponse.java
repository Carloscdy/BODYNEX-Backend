package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AdminReminderResponse {
    private Long id;
    private Long userId;
    private String userName;
    private String userEmail;
    private String type;
    private String title;
    private boolean enabled;
    private String timing;
}
