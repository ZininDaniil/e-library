package org.example.elibrary.model;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record LoanRequest(

        @NotNull(message = "Book id is required")
        @Positive(message = "Book id must be greater than 0")
        Long bookId,

        @NotNull(message = "Reader id is required")
        @Positive(message = "Reader id must be greater than 0")
        Long readerId,

        @NotNull(message = "Due date is required")
        @FutureOrPresent(message = "Due date must be today or in the future")
        LocalDate dueDate
) { }
