package org.example.elibrary.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.elibrary.model.LoanRequest;
import org.example.elibrary.model.LoanResponse;
import org.example.elibrary.service.LoanService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    @Operation(summary = "Loan a book to a reader")
    public LoanResponse loanBook(
            @Valid @RequestBody LoanRequest loanRequest
    ) {
        return loanService.loanBook(loanRequest);
    }

    @PutMapping("/{id}/return")
    @Operation(summary = "Return a book")
    public LoanResponse returnBook(
            @PathVariable("id") Long id
    ) {
        return loanService.returnBook(id);
    }

    @GetMapping("/reader/{readerId}")
    @Operation(summary = "Get reader history")
    public List<LoanResponse> getReaderHistory(
            @PathVariable("readerId") Long readerId
    ) {
        return loanService.getReaderHistory(readerId);
    }

    @GetMapping("/overdue")
    @Operation(summary = "Get all overdue books")
    public List<LoanResponse> getAllOverdueBooks() {
        return loanService.getAllOverdueBooks();
    }
}
