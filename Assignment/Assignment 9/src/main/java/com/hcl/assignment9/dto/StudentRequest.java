package com.hcl.assignment9.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank(message = "Name must not be blank")
        @Size(max = 80, message = "Name must be 80 characters or fewer")
        String name,
        @NotBlank(message = "Course must not be blank")
        @Size(max = 80, message = "Course must be 80 characters or fewer")
        String course) {
}
