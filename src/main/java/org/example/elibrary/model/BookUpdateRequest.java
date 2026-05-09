package org.example.elibrary.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookUpdateRequest(

        @Size(min = 1, max = 255, message = "Title must be between 1 and 255 characters")
        String title,

        @Size(min = 2, max = 100, message = "Author must be between 2 and 100 characters")
        String author,

        @Pattern(
                regexp = "^(?:\\d{9}[\\dXx]|\\d{13})$",
                message = "ISBN must be a valid ISBN-10 or ISBN-13 without separators"
        )
        String isbn,

        @Min(value = 1450, message = "Publication year must be greater than or equal to 1450")
        @Max(value = 2100, message = "Publication year must be less than or equal to 2100")
        Integer publicationYear,

        @Min(value = 0, message = "Total copies must be greater than or equal to 0")
        Integer totalCopies
) { }
