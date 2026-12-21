package com.hcl.books;

import jakarta.validation.constraints.*;

public record BookInput(@NotBlank @Size(max=150) String title, @NotBlank @Size(max=120) String author,
                 @NotNull @Min(0) Integer copies) {}
