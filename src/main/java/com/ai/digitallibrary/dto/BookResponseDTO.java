package com.ai.digitallibrary.dto;

import com.ai.digitallibrary.model.Book;
import com.ai.digitallibrary.util.Genre;

import java.math.BigDecimal;

public record BookResponseDTO(

        Long id,
        String title,
        String author,
        String authorEmail,
        String publisher,
        BigDecimal price,
        Genre genre,
        String description
) {


    public static BookResponseDTO mapToBookResponseDto(Book book) {
        return new BookResponseDTO(book.getId(),
                book.getName(),
                book.getAuthor().getName(),
                book.getAuthor().getEmail(),
                book.getPublisher(),
                book.getPrice(),
                book.getGenre(),
                book.getDescription());
    }
}