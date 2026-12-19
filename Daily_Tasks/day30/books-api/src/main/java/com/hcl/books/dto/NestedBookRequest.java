package com.hcl.books.dto;

import com.hcl.books.validation.ValidIsbn;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record NestedBookRequest(
        @NotBlank(message = "Title must not be blank.") @Size(max = 200) String title,
        @Pattern(regexp = "(?s).*\\S.*", message = "Author must not be blank.") @Size(max = 120) String author,
        @NotBlank(message = "Category is required.") @Size(max = 100) String category,
        @NotNull @Positive(message = "Price must be greater than zero.") BigDecimal price,
        @NotNull @Min(1) Integer publishedYear,
        @NotBlank(message = "ISBN is required.") @ValidIsbn String isbn) {
}
