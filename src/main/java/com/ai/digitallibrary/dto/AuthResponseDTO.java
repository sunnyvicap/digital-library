package com.ai.digitallibrary.dto;

import com.ai.digitallibrary.model.Users;

public record AuthResponseDTO(
        Long userId,
        String message,
        String email
) {

    public static AuthResponseDTO of(Users users) {
        return new AuthResponseDTO(
                users.getId(),
                "Authentication successful",
                users.getUsername()
        );
    }
}
