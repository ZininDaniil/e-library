package org.example.elibrary.model;

import java.time.LocalDate;

public record LoanResponse(
        Long id,
        Long bookId,
        Long readerId,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnDate,
        LoanStatus status
) { }
