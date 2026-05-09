package org.example.elibrary.service;

import lombok.RequiredArgsConstructor;
import org.example.elibrary.entity.Reader;
import org.example.elibrary.exception.ReaderNotFoundException;
import org.example.elibrary.mapper.ReaderMapper;
import org.example.elibrary.model.ReaderCreateRequest;
import org.example.elibrary.model.ReaderResponse;
import org.example.elibrary.model.ReaderUpdateRequest;
import org.example.elibrary.repository.ReaderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReaderService {

    private final ReaderRepository readerRepository;
    private final ReaderMapper readerMapper;

    public List<ReaderResponse> getAllReaders() {
        return readerRepository.findAll()
                .stream()
                .map(readerMapper::entityToResponse)
                .toList();
    }

    public ReaderResponse getReaderById(Long id) {
        return readerMapper.entityToResponse(
                readerRepository.findById(id).orElseThrow(
                        () -> new ReaderNotFoundException(id)));
    }

    public ReaderResponse createReader(ReaderCreateRequest readerCreateRequest) {
        return readerMapper.entityToResponse(readerRepository.save(readerMapper.createRequestToEntity(readerCreateRequest)));
    }

    public ReaderResponse updateReader(Long id, ReaderUpdateRequest readerUpdateRequest) {
        Reader reader = readerRepository.findById(id).orElseThrow(
                () -> new ReaderNotFoundException(id));

        readerMapper.updateEntityFromRequest(readerUpdateRequest, reader);
        return readerMapper.entityToResponse(readerRepository.save(reader));
    }

    public void deleteReader(Long id) {
        if (!readerRepository.existsById(id)) {
            throw new ReaderNotFoundException(id);
        }
        readerRepository.deleteById(id);
    }
}
