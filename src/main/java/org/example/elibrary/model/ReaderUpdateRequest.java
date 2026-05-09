package org.example.elibrary.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ReaderUpdateRequest(

        @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
        String firstName,

        @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
        String lastName,

        @Size(max = 254, message = "Email must not exceed 254 characters")
        @Email(message = "Email format is invalid")
        @Pattern(
                regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\\.[A-Za-z]{2,}$",
                message = "Email format is invalid"
        )
        String email,

        @Pattern(
                regexp = "^\\+?[0-9\\-() ]+$",
                message = "Phone number format is invalid"
        )
        String phone,

        @PastOrPresent(message = "Registration date must not be in the future")
        LocalDate registrationDate
) { }