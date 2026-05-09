package org.example.elibrary.service;

import org.example.elibrary.entity.Reader;
import org.example.elibrary.exception.ReaderNotFoundException;
import org.example.elibrary.mapper.ReaderMapper;
import org.example.elibrary.model.ReaderCreateRequest;
import org.example.elibrary.model.ReaderResponse;
import org.example.elibrary.repository.ReaderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class ReaderServiceTest {

    @Mock
    private ReaderRepository readerRepository;

    @Mock
    private ReaderMapper readerMapper;

    @InjectMocks
    private ReaderService readerService;

    @Test
    void createReader_withValidRequest_savesReader() {
        ReaderCreateRequest request = new ReaderCreateRequest("Ivan", "Petrov", "ivan@example.com", "+79990000000");
        Reader reader = reader(null, "Ivan", "Petrov", "ivan@example.com", "+79990000000");
        Reader savedReader = reader(1L, "Ivan", "Petrov", "ivan@example.com", "+79990000000");
        ReaderResponse expectedResponse = new ReaderResponse(1L, "Ivan", "Petrov", "ivan@example.com", "+79990000000", LocalDate.now());

        when(readerMapper.createRequestToEntity(request)).thenReturn(reader);
        when(readerRepository.save(reader)).thenReturn(savedReader);
        when(readerMapper.entityToResponse(savedReader)).thenReturn(expectedResponse);

        ReaderResponse actualResponse = readerService.createReader(request);

        verify(readerRepository).save(reader);
        assertThat(actualResponse).isEqualTo(expectedResponse);
    }

    @Test
    void getReaderById_whenReaderDoesNotExist_throwsNotFound() {
        Long readerId = 42L;
        when(readerRepository.findById(readerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> readerService.getReaderById(readerId))
                .isInstanceOf(ReaderNotFoundException.class)
                .hasMessageContaining("42");
    }

    @Test
    void deleteReader_whenReaderExists_deletesReaderById() {
        Long readerId = 1L;
        when(readerRepository.existsById(readerId)).thenReturn(true);

        readerService.deleteReader(readerId);

        verify(readerRepository).deleteById(readerId);
    }

    @Test
    void deleteReader_whenReaderDoesNotExist_doesNotDelete() {
        Long readerId = 99L;
        when(readerRepository.existsById(readerId)).thenReturn(false);

        assertThatThrownBy(() -> readerService.deleteReader(readerId))
                .isInstanceOf(ReaderNotFoundException.class)
                .hasMessageContaining("99");

        verify(readerRepository, never()).deleteById(readerId);
    }

    private Reader reader(Long id, String firstName, String lastName, String email, String phone) {
        Reader reader = new Reader();
        reader.setId(id);
        reader.setFirstName(firstName);
        reader.setLastName(lastName);
        reader.setEmail(email);
        reader.setPhone(phone);
        reader.setRegistrationDate(LocalDate.now());
        return reader;
    }
}
