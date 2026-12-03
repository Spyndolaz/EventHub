package com.example.eventhub.dto.auth;

import java.util.List;

public record TokenResponse(
        String token,
        String tokenType,
        long expiresInMinutes,
        String username,
        List<String> roles
) {
}
