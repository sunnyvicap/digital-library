package com.ai.digitallibrary.dto;

import com.ai.digitallibrary.model.Users;

public record AuthResponseDTO(
        Long userId,
        String message,
        String email,
        String token,
        String tokenType
) {

    public static AuthResponseDTO of(Users users, String token) {
        return new AuthResponseDTO(
                users.getId(),
                "Authentication successful",
                users.getUsername(),
                token,
                "Bearer"
        );
    }
}
