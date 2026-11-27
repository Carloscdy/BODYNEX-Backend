package com.bodynex.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AdminAlertResponse {
    private Long id;
    private Long userId;
    private String userName;
    private String userEmail;
    private String title;
    private String message;
    private String type;
    private Boolean isRead;
    private String sentAt;
}