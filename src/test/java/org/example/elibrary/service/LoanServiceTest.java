package org.example.elibrary.service;

import org.example.elibrary.entity.Book;
import org.example.elibrary.entity.Loan;
import org.example.elibrary.entity.Reader;
import org.example.elibrary.exception.BusinessConflictException;
import org.example.elibrary.mapper.LoanMapper;
import org.example.elibrary.model.LoanRequest;
import org.example.elibrary.model.LoanResponse;
import org.example.elibrary.model.LoanStatus;
import org.example.elibrary.repository.BookRepository;
import org.example.elibrary.repository.LoanRepository;
import org.example.elibrary.repository.ReaderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private ReaderRepository readerRepository;

    @Mock
    private LoanMapper loanMapper;

    @InjectMocks
    private LoanService loanService;

    @Test
    void loanBook_whenBookIsAvailable_decreasesAvailableCopiesAndSavesActiveLoan() {
        LocalDate dueDate = LocalDate.now().plusDays(14);
        Book book = book(1L, 3, 2);
        Reader reader = reader(1L);
        Loan savedLoan = loan(10L, book, reader, LoanStatus.ACTIVE, null);
        LoanResponse expectedResponse = new LoanResponse(10L, 1L, 1L, LocalDate.now(), dueDate, null, LoanStatus.ACTIVE);
        LoanRequest request = new LoanRequest(1L, 1L, dueDate);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(readerRepository.findById(1L)).thenReturn(Optional.of(reader));
        when(loanRepository.save(any(Loan.class))).thenReturn(savedLoan);
        when(loanMapper.entityToResponse(savedLoan)).thenReturn(expectedResponse);

        LoanResponse actualResponse = loanService.loanBook(request);

        ArgumentCaptor<Loan> loanCaptor = ArgumentCaptor.forClass(Loan.class);
        verify(loanRepository).save(loanCaptor.capture());
        assertThat(book.getAvailableCopies()).isEqualTo(1);
        assertThat(loanCaptor.getValue().getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(loanCaptor.getValue().getDueDate()).isEqualTo(dueDate);
        assertThat(actualResponse).isEqualTo(expectedResponse);
    }

    @Test
    void loanBook_whenBookHasNoAvailableCopies_throwsConflictAndDoesNotSave() {
        Book book = book(1L, 3, 0);
        LoanRequest request = new LoanRequest(1L, 1L, LocalDate.now().plusDays(14));

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(readerRepository.findById(1L)).thenReturn(Optional.of(reader(1L)));

        assertThatThrownBy(() -> loanService.loanBook(request))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("no available copies");

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void returnBook_whenLoanIsActive_marksLoanReturnedAndIncreasesAvailableCopies() {
        Book book = book(1L, 3, 1);
        Reader reader = reader(1L);
        Loan loan = loan(10L, book, reader, LoanStatus.ACTIVE, null);
        LoanResponse expectedResponse = new LoanResponse(10L, 1L, 1L, LocalDate.now(), LocalDate.now().plusDays(7), LocalDate.now(), LoanStatus.RETURNED);

        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(loan)).thenReturn(loan);
        when(loanMapper.entityToResponse(loan)).thenReturn(expectedResponse);

        LoanResponse actualResponse = loanService.returnBook(10L);

        assertThat(book.getAvailableCopies()).isEqualTo(2);
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(loan.getReturnDate()).isEqualTo(LocalDate.now());
        assertThat(actualResponse).isEqualTo(expectedResponse);
    }

    @Test
    void returnBook_whenLoanAlreadyReturned_throwsConflictAndDoesNotSave() {
        Book book = book(1L, 3, 2);
        Loan loan = loan(10L, book, reader(1L), LoanStatus.RETURNED, LocalDate.now());

        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.returnBook(10L))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("already been returned");

        verify(loanRepository, never()).save(any(Loan.class));
    }

    private Book book(Long id, Integer totalCopies, Integer availableCopies) {
        Book book = new Book();
        book.setId(id);
        book.setTitle("Effective Java");
        book.setAuthor("Joshua Bloch");
        book.setIsbn("9780134685991");
        book.setPublicationYear(2018);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(availableCopies);
        return book;
    }

    private Reader reader(Long id) {
        Reader reader = new Reader();
        reader.setId(id);
        reader.setFirstName("Ivan");
        reader.setLastName("Petrov");
        reader.setEmail("ivan@example.com");
        reader.setPhone("+79990000000");
        reader.setRegistrationDate(LocalDate.now());
        return reader;
    }

    private Loan loan(Long id, Book book, Reader reader, LoanStatus status, LocalDate returnDate) {
        Loan loan = Loan.builder()
                .book(book)
                .reader(reader)
                .loanDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(7))
                .status(status)
                .build();
        loan.setId(id);
        loan.setReturnDate(returnDate);
        return loan;
    }
}
