package org.example.elibrary.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.elibrary.model.BookCreateRequest;
import org.example.elibrary.model.BookResponse;
import org.example.elibrary.model.BookUpdateRequest;
import org.example.elibrary.service.BookService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    @Operation(summary = "Get all books")
    public List<BookResponse> getAllBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get specific book by id")
    public BookResponse getBookById(
            @PathVariable("id") Long id
    ) {
        return bookService.getBookById(id);
    }

    @PostMapping
    @Operation(summary = "Add new book")
    public BookResponse createBook(
            @Valid @RequestBody BookCreateRequest bookCreateRequest
    ) {
        return bookService.createBook(bookCreateRequest);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update existing book")
    public BookResponse updateBook(
            @PathVariable("id") Long id,
            @Valid @RequestBody BookUpdateRequest bookUpdateRequest
    ) {
        return bookService.updateBook(bookUpdateRequest, id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete book")
    public void deleteBook(
            @PathVariable("id") Long id
    ) {
        bookService.deleteBook(id);
    }

    @GetMapping("/search")
    @Operation(summary = "Search for a book by title and author")
    public List<BookResponse> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String isbn
    ) {
        return bookService.searchBooks(title, author, isbn);
    }
}
