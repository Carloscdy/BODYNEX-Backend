package com.bodynex.dto.request;

import lombok.Data;

@Data
public class AlertRequest {
    private Long familyMemberId;  // the accepted family link
    private String message;       // optional custom message
}
