package com.hcl.books.dto;

import java.math.BigDecimal;
import com.hcl.books.validation.ValidIsbn;
import jakarta.validation.constraints.*;

public record BookUpdateRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "Title must not be blank.") @Size(max = 200) String title,
        @Pattern(regexp = "(?s).*\\S.*", message = "Author must not be blank.") @Size(max = 120) String author,
        @Pattern(regexp = "(?s).*\\S.*", message = "Category must not be blank.") @Size(max = 100) String category,
        @Positive(message = "Price must be greater than zero.") BigDecimal price,
        @Min(1) Integer publishedYear,
        @Pattern(regexp = "(?s).*\\S.*", message = "ISBN must not be blank.") @ValidIsbn String isbn) {
}
