package org.example.elibrary.model;

import java.time.LocalDate;

public record ReaderResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate registrationDate
) { }
