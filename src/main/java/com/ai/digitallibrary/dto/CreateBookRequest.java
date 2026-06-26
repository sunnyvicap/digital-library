package com.ai.digitallibrary.dto;

import com.ai.digitallibrary.model.Author;
import com.ai.digitallibrary.util.Genre;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record CreateBookRequest(

        @NotBlank(message = "Book name cannot be blank")
        String name,
        String publisher,
        @Min(value = 1, message = "Book price cannot be zero or negative")
        BigDecimal price,
        Genre genre,
        String description,
        Author author
) {
}
