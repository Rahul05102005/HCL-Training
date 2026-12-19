package com.hcl.books.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) return true;
        String isbn = value.replaceAll("[\\s-]", "");
        if (isbn.matches("[0-9]{9}[0-9Xx]")) {
            int sum = 0;
            for (int i = 0; i < 9; i++) {
                sum += (isbn.charAt(i) - '0') * (10 - i);
            }
            char last = isbn.charAt(9);
            sum += last == 'X' || last == 'x' ? 10 : last - '0';
            return sum % 11 == 0;
        }
        if (isbn.matches("97[89][0-9]{10}")) {
            int sum = 0;
            for (int i = 0; i < isbn.length(); i++) {
                sum += (isbn.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
            }
            return sum % 10 == 0;
        }
        return false;
    }
}
