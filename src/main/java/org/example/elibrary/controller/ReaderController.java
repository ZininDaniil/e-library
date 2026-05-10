package org.example.elibrary.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.elibrary.model.ReaderCreateRequest;
import org.example.elibrary.model.ReaderResponse;
import org.example.elibrary.model.ReaderUpdateRequest;
import org.example.elibrary.service.ReaderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/readers")
@RequiredArgsConstructor
public class ReaderController {

    private final ReaderService readerService;

    @GetMapping
    @Operation(summary = "Get all readers")
    public Page<ReaderResponse> getAllReaders(Pageable pageable) {
        return readerService.getAllReaders(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific reader by id")
    public ReaderResponse getReaderById(
            @PathVariable("id") Long id
    ) {
        return readerService.getReaderById(id);
    }

    @PostMapping
    @Operation(summary = "Create reader")
    public ReaderResponse createReader(
            @Valid @RequestBody ReaderCreateRequest readerCreateRequest
    ) {
        return readerService.createReader(readerCreateRequest);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update reader")
    public ReaderResponse updateReader(
            @PathVariable("id") Long id,
            @Valid @RequestBody ReaderUpdateRequest readerUpdateRequest
    ) {
        return readerService.updateReader(id, readerUpdateRequest);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete reader")
    public void deleteReader(
            @PathVariable("id") Long id
    ) {
        readerService.deleteReader(id);
    }
}
