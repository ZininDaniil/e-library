package org.example.elibrary.service;

import lombok.RequiredArgsConstructor;
import org.example.elibrary.entity.Book;
import org.example.elibrary.exception.BookNotFoundException;
import org.example.elibrary.exception.BusinessConflictException;
import org.example.elibrary.exception.DuplicateIsbnException;
import org.example.elibrary.mapper.BookMapper;
import org.example.elibrary.model.BookCreateRequest;
import org.example.elibrary.model.BookResponse;
import org.example.elibrary.model.BookUpdateRequest;
import org.example.elibrary.repository.BookRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    public Page<BookResponse> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable)
                .map(bookMapper::entityToResponse);
    }

    public BookResponse getBookById(Long id) {
        return bookMapper.entityToResponse(
                bookRepository.findById(id)
                        .orElseThrow(() -> new BookNotFoundException(id)));
    }

    public BookResponse createBook(BookCreateRequest bookCreateRequest) {
        String normalizedIsbn = normalizeIsbn(bookCreateRequest.isbn());

        if (bookRepository.existsByIsbn(normalizedIsbn)) {
            throw new DuplicateIsbnException(normalizedIsbn);
        }

        Book book = bookMapper.createRequestToEntity(bookCreateRequest);
        book.setIsbn(normalizedIsbn);

        try {
            return bookMapper.entityToResponse(bookRepository.save(book));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateIsbnException(normalizedIsbn);
        }
    }

    public BookResponse updateBook(BookUpdateRequest bookUpdateRequest, Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        String normalizedIsbn = normalizeIsbn(bookUpdateRequest.isbn());
        if (normalizedIsbn != null && bookRepository.existsByIsbnAndIdNot(normalizedIsbn, id)) {
            throw new DuplicateIsbnException(normalizedIsbn);
        }

        Integer oldTotalCopies = book.getTotalCopies();
        bookMapper.updateEntityFromRequest(bookUpdateRequest, book);
        if (normalizedIsbn != null) {
            book.setIsbn(normalizedIsbn);
        }
        updateAvailableCopiesAfterTotalChange(book, oldTotalCopies);

        try {
            return bookMapper.entityToResponse(bookRepository.save(book));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateIsbnException(book.getIsbn());
        }
    }

    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }

    public Page<BookResponse> searchBooks(String title, String author, String isbn, Pageable pageable) {
        return bookRepository.findAllByTitleAndAuthor(title, author, normalizeIsbn(isbn), pageable)
                .map(bookMapper::entityToResponse);
    }

    private String normalizeIsbn(String isbn) {
        return isbn == null
                ? null
                : isbn.replaceAll("[-\\s]", "").toUpperCase();
    }

    private void updateAvailableCopiesAfterTotalChange(Book book, Integer oldTotalCopies) {
        if (book.getTotalCopies().equals(oldTotalCopies)) {
            return;
        }

        int loanedCopies = oldTotalCopies - book.getAvailableCopies();
        int newAvailableCopies = book.getTotalCopies() - loanedCopies;

        if (newAvailableCopies < 0) {
            throw new BusinessConflictException("Total copies cannot be less than already loaned copies.");
        }

        book.setAvailableCopies(newAvailableCopies);
    }
}
