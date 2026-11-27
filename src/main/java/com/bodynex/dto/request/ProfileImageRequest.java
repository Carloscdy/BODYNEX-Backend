package com.bodynex.dto.request;

import lombok.Data;

@Data
public class ProfileImageRequest {
    private String image;   // Base64 (no data-uri prefix)
}