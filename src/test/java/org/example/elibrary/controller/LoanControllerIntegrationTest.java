package org.example.elibrary.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.elibrary.entity.Book;
import org.example.elibrary.entity.Loan;
import org.example.elibrary.entity.Reader;
import org.example.elibrary.model.LoanRequest;
import org.example.elibrary.model.LoanStatus;
import org.example.elibrary.repository.BookRepository;
import org.example.elibrary.repository.LoanRepository;
import org.example.elibrary.repository.ReaderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoanControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private ReaderRepository readerRepository;

    @Autowired
    private LoanRepository loanRepository;

    @BeforeEach
    void cleanDatabase() {
        loanRepository.deleteAll();
        readerRepository.deleteAll();
        bookRepository.deleteAll();
    }

    @Test
    void loanBook_withAvailableBook_createsLoanAndDecreasesAvailableCopies() throws Exception {
        Book savedBook = bookRepository.save(book(3, 3));
        Reader savedReader = readerRepository.save(reader());
        LoanRequest request = new LoanRequest(savedBook.getId(), savedReader.getId(), LocalDate.now().plusDays(14));

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.bookId").value(savedBook.getId()))
                .andExpect(jsonPath("$.readerId").value(savedReader.getId()))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        Book updatedBook = bookRepository.findById(savedBook.getId()).orElseThrow();
        assertThat(updatedBook.getAvailableCopies()).isEqualTo(2);
    }

    @Test
    void loanBook_whenBookHasNoAvailableCopies_returnsConflict() throws Exception {
        Book savedBook = bookRepository.save(book(1, 0));
        Reader savedReader = readerRepository.save(reader());
        LoanRequest request = new LoanRequest(savedBook.getId(), savedReader.getId(), LocalDate.now().plusDays(14));

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Business conflict"));
    }

    @Test
    void returnBook_withActiveLoan_marksReturnedAndIncreasesAvailableCopies() throws Exception {
        Book savedBook = bookRepository.save(book(3, 2));
        Reader savedReader = readerRepository.save(reader());
        Loan savedLoan = loanRepository.save(loan(savedBook, savedReader, LoanStatus.ACTIVE, null));

        mockMvc.perform(put("/api/loans/{id}/return", savedLoan.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedLoan.getId()))
                .andExpect(jsonPath("$.status").value("RETURNED"))
                .andExpect(jsonPath("$.returnDate").value(LocalDate.now().toString()));

        Book updatedBook = bookRepository.findById(savedBook.getId()).orElseThrow();
        Loan updatedLoan = loanRepository.findById(savedLoan.getId()).orElseThrow();
        assertThat(updatedBook.getAvailableCopies()).isEqualTo(3);
        assertThat(updatedLoan.getStatus()).isEqualTo(LoanStatus.RETURNED);
    }

    @Test
    void getReaderHistory_returnsOnlyReaderLoans() throws Exception {
        Book savedBook = bookRepository.save(book(3, 1));
        Reader firstReader = readerRepository.save(reader());
        Reader secondReader = readerRepository.save(reader("Petr", "Sidorov", "petr@example.com", "+78880000000"));
        loanRepository.save(loan(savedBook, firstReader, LoanStatus.ACTIVE, null));
        loanRepository.save(loan(savedBook, secondReader, LoanStatus.ACTIVE, null));

        mockMvc.perform(get("/api/loans/reader/{readerId}", firstReader.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].readerId").value(firstReader.getId()))
                .andExpect(jsonPath("$.content[1]").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getOverdueLoans_returnsLoansWithOverdueStatus() throws Exception {
        Book savedBook = bookRepository.save(book(3, 1));
        Reader savedReader = readerRepository.save(reader());
        loanRepository.save(loan(savedBook, savedReader, LoanStatus.OVERDUE, null));
        loanRepository.save(loan(savedBook, savedReader, LoanStatus.ACTIVE, null));

        mockMvc.perform(get("/api/loans/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("OVERDUE"))
                .andExpect(jsonPath("$.content[1]").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    private Book book(Integer totalCopies, Integer availableCopies) {
        Book book = new Book();
        book.setTitle("Effective Java");
        book.setAuthor("Joshua Bloch");
        book.setIsbn("9780134685991");
        book.setPublicationYear(2018);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(availableCopies);
        return book;
    }

    private Reader reader() {
        return reader("Ivan", "Petrov", "ivan@example.com", "+79990000000");
    }

    private Reader reader(String firstName, String lastName, String email, String phone) {
        Reader reader = new Reader();
        reader.setFirstName(firstName);
        reader.setLastName(lastName);
        reader.setEmail(email);
        reader.setPhone(phone);
        reader.setRegistrationDate(LocalDate.now());
        return reader;
    }

    private Loan loan(Book book, Reader reader, LoanStatus status, LocalDate returnDate) {
        Loan loan = Loan.builder()
                .book(book)
                .reader(reader)
                .loanDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(14))
                .status(status)
                .build();
        loan.setReturnDate(returnDate);
        return loan;
    }
}
