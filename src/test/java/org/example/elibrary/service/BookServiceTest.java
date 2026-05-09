package org.example.elibrary.service;

import org.example.elibrary.entity.Book;
import org.example.elibrary.exception.BookNotFoundException;
import org.example.elibrary.exception.BusinessConflictException;
import org.example.elibrary.exception.DuplicateIsbnException;
import org.example.elibrary.mapper.BookMapper;
import org.example.elibrary.model.BookCreateRequest;
import org.example.elibrary.model.BookResponse;
import org.example.elibrary.model.BookUpdateRequest;
import org.example.elibrary.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private BookService bookService;

    @Test
    void createBook_withUniqueIsbn_savesBookWithNormalizedIsbn() {
        BookCreateRequest request = new BookCreateRequest(
                "Effective Java",
                "Joshua Bloch",
                "978 0134685991",
                2018,
                3
        );
        Book book = book(null, "Effective Java", "Joshua Bloch", "9780134685991", 2018, 3, 3);
        Book savedBook = book(1L, "Effective Java", "Joshua Bloch", "9780134685991", 2018, 3, 3);
        BookResponse expectedResponse = new BookResponse(1L, "Effective Java", "Joshua Bloch", "9780134685991", 2018, 3, 3);

        when(bookRepository.existsByIsbn("9780134685991")).thenReturn(false);
        when(bookMapper.createRequestToEntity(request)).thenReturn(book);
        when(bookRepository.save(any(Book.class))).thenReturn(savedBook);
        when(bookMapper.entityToResponse(savedBook)).thenReturn(expectedResponse);

        BookResponse actualResponse = bookService.createBook(request);

        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(bookCaptor.capture());
        assertThat(bookCaptor.getValue().getIsbn()).isEqualTo("9780134685991");
        assertThat(actualResponse).isEqualTo(expectedResponse);
    }

    @Test
    void createBook_withDuplicateIsbn_throwsConflictAndDoesNotSave() {
        BookCreateRequest request = new BookCreateRequest(
                "Effective Java",
                "Joshua Bloch",
                "9780134685991",
                2018,
                3
        );

        when(bookRepository.existsByIsbn("9780134685991")).thenReturn(true);

        assertThatThrownBy(() -> bookService.createBook(request))
                .isInstanceOf(DuplicateIsbnException.class)
                .hasMessageContaining("9780134685991");

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void updateBook_whenTotalCopiesLessThanLoanedCopies_throwsConflictAndDoesNotSave() {
        Long bookId = 1L;
        Book existingBook = book(bookId, "Clean Code", "Robert Martin", "9780132350884", 2008, 5, 2);
        BookUpdateRequest request = new BookUpdateRequest(null, null, null, null, 2);

        when(bookRepository.findById(bookId)).thenReturn(Optional.of(existingBook));
        doAnswer(invocation -> {
            BookUpdateRequest updateRequest = invocation.getArgument(0);
            Book book = invocation.getArgument(1);
            book.setTotalCopies(updateRequest.totalCopies());
            return null;
        }).when(bookMapper).updateEntityFromRequest(request, existingBook);

        assertThatThrownBy(() -> bookService.updateBook(request, bookId))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("Total copies");

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void deleteBook_whenBookDoesNotExist_throwsNotFoundAndDoesNotDelete() {
        Long bookId = 99L;
        when(bookRepository.existsById(bookId)).thenReturn(false);

        assertThatThrownBy(() -> bookService.deleteBook(bookId))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("99");

        verify(bookRepository, never()).deleteById(bookId);
    }

    private Book book(Long id, String title, String author, String isbn,
                      Integer publicationYear, Integer totalCopies, Integer availableCopies) {
        Book book = new Book();
        book.setId(id);
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setPublicationYear(publicationYear);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(availableCopies);
        return book;
    }
}
