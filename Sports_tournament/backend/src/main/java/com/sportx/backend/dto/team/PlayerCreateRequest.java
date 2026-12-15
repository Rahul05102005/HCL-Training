package com.sportx.backend.dto.team;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerCreateRequest {

    @NotBlank(message = "Player full name is required")
    private String fullName;

    @PositiveOrZero(message = "Jersey number cannot be negative")
    private Integer jerseyNumber;

    @Size(max = 80, message = "Position must not exceed 80 characters")
    private String position;
    @Size(max = 50, message = "Student roll number must not exceed 50 characters")
    private String studentRollNo;

    @Email(message = "Contact email must be a valid email address")
    @Size(max = 254, message = "Contact email must not exceed 254 characters")
    private String contactEmail;
    private Boolean isCaptain;
}
