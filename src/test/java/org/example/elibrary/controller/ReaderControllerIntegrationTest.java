package org.example.elibrary.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.elibrary.entity.Reader;
import org.example.elibrary.model.ReaderCreateRequest;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReaderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ReaderRepository readerRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void cleanDatabase() {
        loanRepository.deleteAll();
        bookRepository.deleteAll();
        readerRepository.deleteAll();
    }

    @Test
    void createReader_withValidRequest_returnsReaderAndSavesRegistrationDate() throws Exception {
        ReaderCreateRequest request = new ReaderCreateRequest(
                "Ivan",
                "Petrov",
                "ivan@example.com",
                "+79990000000"
        );

        mockMvc.perform(post("/api/readers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.firstName").value("Ivan"))
                .andExpect(jsonPath("$.registrationDate").value(LocalDate.now().toString()));

        assertThat(readerRepository.findAll()).hasSize(1);
    }

    @Test
    void createReader_withInvalidEmailAndPhone_returnsBadRequest() throws Exception {
        ReaderCreateRequest request = new ReaderCreateRequest(
                "Ivan",
                "Petrov",
                "wrong-email",
                "phone"
        );

        mockMvc.perform(post("/api/readers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.phone").exists());
    }

    @Test
    void getReaderById_whenReaderExists_returnsReader() throws Exception {
        Reader reader = reader("Ivan", "Petrov", "ivan@example.com", "+79990000000");
        Reader savedReader = readerRepository.save(reader);

        mockMvc.perform(get("/api/readers/{id}", savedReader.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedReader.getId()))
                .andExpect(jsonPath("$.email").value("ivan@example.com"));
    }

    @Test
    void getAllReaders_withPageAndSize_returnsRequestedPage() throws Exception {
        readerRepository.save(reader("Ivan", "Petrov", "ivan@example.com", "+79990000000"));
        readerRepository.save(reader("Anna", "Ivanova", "anna@example.com", "+78880000000"));
        readerRepository.save(reader("Petr", "Sidorov", "petr@example.com", "+77770000000"));

        mockMvc.perform(get("/api/readers")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "firstName,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].firstName").value("Anna"))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    void getAllReaders_withInvalidSortProperty_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/readers")
                        .param("sort", "[\"email\"]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid sort property"));
    }

    @Test
    void deleteReader_whenReaderDoesNotExist_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/readers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"));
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
}
