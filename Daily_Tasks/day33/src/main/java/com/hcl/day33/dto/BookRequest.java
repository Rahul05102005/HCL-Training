package com.hcl.day33.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record BookRequest(
        @NotBlank @Size(max=120) String title,
        @NotNull @Pattern(regexp="([0-9]{9}[0-9X]|[0-9]{13})") String isbn,
        @NotNull @Positive @Digits(integer=8,fraction=2) BigDecimal price,
        @NotNull @PositiveOrZero Integer availableCopies,
        @NotNull @Positive Long authorId,
        @PositiveOrZero Long version) {}
