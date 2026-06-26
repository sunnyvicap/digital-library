package com.ai.digitallibrary.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record SignUpRequest(

        @NotBlank(message = "Please provide a valid email address")
        @Email(message = "Please provide a valid email address")
        String email,

        @NotBlank(message = "Please provide a valid first name")
        String firstName,

        @NotBlank(message = "Please provide a valid last name")
        String lastName,

        String role,

        @Min(value = 8, message = "Password cannot be less than 8 characters")
        String password
) {
}
