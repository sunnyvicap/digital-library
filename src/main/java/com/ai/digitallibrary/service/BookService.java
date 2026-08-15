package com.ai.digitallibrary.service;


import com.ai.digitallibrary.dto.BookResponseDTO;
import com.ai.digitallibrary.dto.CreateBookRequest;
import com.ai.digitallibrary.exception.BadRequestException;
import com.ai.digitallibrary.model.Author;
import com.ai.digitallibrary.model.Book;
import com.ai.digitallibrary.repository.AuthorRepository;
import com.ai.digitallibrary.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {


    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    @Autowired
    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }


    public BookResponseDTO createBook(CreateBookRequest request) {

        // check if author is already present in the database
        Optional<Author> isNewAuthor = authorRepository.findByEmail(request.author().getEmail());
        Author author = isNewAuthor.orElse(request.author());

        Book book = Book.builder()
                .name(request.name())
                .publisher(request.publisher())
                .description(request.description())
                .price(request.price())
                .genre(request.genre())
                .author(author)
                .build();

        Book saved = bookRepository.save(book);
        return BookResponseDTO.mapToBookResponseDto(saved);
    }

    public BookResponseDTO getBookById(Long bookId) {
        return BookResponseDTO.mapToBookResponseDto(bookRepository.findById(bookId)
                .orElseThrow(() -> new BadRequestException("Book not found", "getBookById", String.valueOf(bookId))));
    }


    public List<BookResponseDTO> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(BookResponseDTO::mapToBookResponseDto)
                .toList();
    }
}
