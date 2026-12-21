package com.hcl.day33.dto;

import jakarta.validation.constraints.*;

public record AuthorRequest(@NotBlank @Size(max=120) String name,
                            @NotBlank @Email @Size(max=150) String email) {}
