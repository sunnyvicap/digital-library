package com.ai.digitallibrary.controller;

import com.ai.digitallibrary.dto.ApiResponse;
import com.ai.digitallibrary.dto.BookResponseDTO;
import com.ai.digitallibrary.dto.CreateBookRequest;
import com.ai.digitallibrary.service.BookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/book")
public class BookController {

    private final BookService bookService;

    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }


    @PostMapping("/create-book")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookResponseDTO> createBook(@RequestBody CreateBookRequest bookRequest) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookService.createBook(bookRequest));
    }

    @GetMapping("/{bookId}")
    public ResponseEntity<BookResponseDTO> getBookById(@PathVariable Long bookId) {
        return ResponseEntity.ok(bookService.getBookById(bookId));
    }

    @GetMapping("/all-books")
    public ResponseEntity<ApiResponse<List<BookResponseDTO>>> getAllBooks() {

        List<BookResponseDTO> responseDto = bookService.getAllBooks();

        ApiResponse<List<BookResponseDTO>> response = ApiResponse.<List<BookResponseDTO>>builder()
                .data(responseDto)
                .build();

        return ResponseEntity.ok(response);
    }
}
