package org.example.elibrary.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.elibrary.entity.Book;
import org.example.elibrary.model.BookCreateRequest;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private ReaderRepository readerRepository;

    @BeforeEach
    void cleanDatabase() {
        loanRepository.deleteAll();
        readerRepository.deleteAll();
        bookRepository.deleteAll();
    }

    @Test
    void createBook_withValidRequest_returnsCreatedBookAndSavesIt() throws Exception {
        BookCreateRequest request = new BookCreateRequest(
                "Effective Java",
                "Joshua Bloch",
                "9780134685991",
                2018,
                3
        );

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.availableCopies").value(3));

        assertThat(bookRepository.findAll()).hasSize(1);
        assertThat(bookRepository.findAll().getFirst().getAvailableCopies()).isEqualTo(3);
    }

    @Test
    void createBook_withInvalidRequest_returnsBadRequestWithValidationErrors() throws Exception {
        BookCreateRequest request = new BookCreateRequest("", "A", "123", 1200, 0);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.isbn").exists())
                .andExpect(jsonPath("$.errors.totalCopies").exists());
    }

    @Test
    void createBook_withDuplicateIsbn_returnsConflict() throws Exception {
        bookRepository.save(book("Effective Java", "Joshua Bloch", "9780134685991", 2018, 3, 3));
        BookCreateRequest request = new BookCreateRequest(
                "Effective Java",
                "Joshua Bloch",
                "9780134685991",
                2018,
                3
        );

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("ISBN duplication"));
    }

    @Test
    void searchBooks_byTitleAuthorAndIsbn_returnsMatchingBooks() throws Exception {
        bookRepository.save(book("Effective Java", "Joshua Bloch", "9780134685991", 2018, 3, 3));
        bookRepository.save(book("Clean Code", "Robert Martin", "9780132350884", 2008, 2, 2));

        mockMvc.perform(get("/api/books/search")
                        .param("title", "Effective")
                        .param("author", "Bloch")
                        .param("isbn", "9780134685991"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Effective Java"))
                .andExpect(jsonPath("$.content[0].isbn").value("9780134685991"))
                .andExpect(jsonPath("$.content[1]").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getAllBooks_withPageAndSize_returnsRequestedPage() throws Exception {
        bookRepository.save(book("Effective Java", "Joshua Bloch", "9780134685991", 2018, 3, 3));
        bookRepository.save(book("Clean Code", "Robert Martin", "9780132350884", 2008, 2, 2));
        bookRepository.save(book("Domain-Driven Design", "Eric Evans", "9780321125217", 2003, 1, 1));

        mockMvc.perform(get("/api/books")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Clean Code"))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    void deleteBook_whenBookDoesNotExist_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"));
    }

    private Book book(String title, String author, String isbn,
                      Integer publicationYear, Integer totalCopies, Integer availableCopies) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setPublicationYear(publicationYear);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(availableCopies);
        return book;
    }
}
