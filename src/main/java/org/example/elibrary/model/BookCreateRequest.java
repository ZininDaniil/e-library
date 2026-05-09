package org.example.elibrary.model;

import jakarta.validation.constraints.*;

public record BookCreateRequest(

        @NotBlank(message = "Title is required")
        @Size(min = 1, max = 255, message = "Title must be between 1 and 255 characters")
        String title,

        @NotBlank(message = "Author is required")
        @Size(min = 2, max = 100, message = "Author must be between 2 and 100 characters")
        String author,

        @NotBlank(message = "ISBN is required")
        @Pattern(
                regexp = "^(?:\\d{9}[\\dXx]|\\d{13})$",
                message = "ISBN must be a valid ISBN-10 or ISBN-13 without separators"
        )
        String isbn,

        @NotNull(message = "Publication year is required")
        @Min(value = 1450, message = "Publication year must be greater than or equal to 1450")
        @Max(value = 2100, message = "Publication year must be less than or equal to 2100")
        Integer publicationYear,

        @NotNull(message = "Total copies is required")
        @Min(value = 1, message = "Total copies must be at least 1")
        Integer totalCopies
) { }
