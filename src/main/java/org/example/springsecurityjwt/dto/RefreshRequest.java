package org.example.springsecurityjwt.dto;

import lombok.Data;

@Data
public class RefreshRequest {
    private String refreshToken;
}
