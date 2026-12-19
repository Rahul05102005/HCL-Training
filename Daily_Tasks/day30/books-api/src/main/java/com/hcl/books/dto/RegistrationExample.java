package com.hcl.books.dto;

import com.hcl.books.validation.OnCreate;
import com.hcl.books.validation.OnUpdate;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record RegistrationExample(
        @NotBlank(groups = OnCreate.class)
        @Size(min = 2, max = 100, groups = {OnCreate.class, OnUpdate.class})
        String name,
        @Email(groups = {OnCreate.class, OnUpdate.class}) String email,
        @Future(groups = {OnCreate.class, OnUpdate.class}) LocalDate reservationDate) {
}
