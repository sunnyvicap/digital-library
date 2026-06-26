package com.ai.digitallibrary.dto;

import com.ai.digitallibrary.model.Users;

public record UserResponseDTO(
        Long userId,
        String firstName,
        String lastName,
        boolean isActive,
        String email,
        String role) {

    public static UserResponseDTO of(Users users ){
        return new UserResponseDTO(
                users.getId(),
                users.getFirstName(),
                users.getLastName(),
                users.isActive(),
                users.getEmail(),
                users.getRole().name()
        );
    }

}
