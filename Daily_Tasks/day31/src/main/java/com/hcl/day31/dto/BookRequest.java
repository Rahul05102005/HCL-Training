package com.hcl.day31.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
public record BookRequest(
        @Schema(example="Emma") @NotBlank @Size(max=120) String title,
        @Schema(example="Jane Austen") @NotBlank @Size(max=100) String author,
        @Schema(example="9780141439587", description="10 or 13 characters without hyphens")
        @NotNull @Pattern(regexp="([0-9]{9}[0-9X]|[0-9]{13})") String isbn,
        @Schema(example="299.00") @NotNull @Positive @Digits(integer=8, fraction=2) BigDecimal price) {}
