package com.sportx.backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = TournamentDateValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTournamentDates {
    String message() default "End date must be on or after start date.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
