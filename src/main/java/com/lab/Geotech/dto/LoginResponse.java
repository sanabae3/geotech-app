// src/main/java/com/lab/Geotech/dto/LoginResponse.java
package com.lab.Geotech.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token; // Short-lived access token (e.g., 10 hours)
    private String refreshToken;  // Long-lived refresh token (e.g., 7 days)
    private String message; // Status message
}