package com.sportx.backend.validation;

import com.sportx.backend.dto.tournament.TournamentCreateRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;

public class TournamentDateValidator implements ConstraintValidator<ValidTournamentDates, TournamentCreateRequest> {
    @Override
    public boolean isValid(TournamentCreateRequest request, ConstraintValidatorContext context) {
        if (request == null || isValidRange(request.startDate(), request.endDate())) return true;
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("endDate").addConstraintViolation();
        return false;
    }

    public static boolean isValidRange(LocalDate start, LocalDate end) {
        return start == null || end == null || !end.isBefore(start);
    }
}
