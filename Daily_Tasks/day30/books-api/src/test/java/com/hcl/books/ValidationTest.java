package com.hcl.books;

import com.hcl.books.controller.BookController;
import com.hcl.books.dto.RegistrationExample;
import com.hcl.books.exception.GlobalExceptionHandler;
import com.hcl.books.service.BookService;
import com.hcl.books.validation.IsbnValidator;
import com.hcl.books.validation.OnCreate;
import com.hcl.books.validation.OnUpdate;
import jakarta.validation.Validation;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ValidationTest {
    @Test
    void isbnChecksumsAndFormatting() {
        var validator = new IsbnValidator();
        assertTrue(validator.isValid("0-306-40615-2", null));
        assertTrue(validator.isValid("0-8044-2957-X", null));
        assertTrue(validator.isValid("978 0 306 40615 7", null));
        assertFalse(validator.isValid("9780306406158", null));
        assertFalse(validator.isValid("0306406153", null));
        assertFalse(validator.isValid("978030640615A", null));
        assertFalse(validator.isValid("1234567890128", null));
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid(" ", null));
    }

    @Test
    void validationGroupsUseDifferentRequiredFields() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var omitted = new RegistrationExample(null, null, null);
            assertEquals(1, validator.validate(omitted, OnCreate.class).size());
            assertTrue(validator.validate(omitted, OnUpdate.class).isEmpty());
            var invalid = new RegistrationExample("A", "wrong", LocalDate.now().minusDays(1));
            assertEquals(3, validator.validate(invalid, OnUpdate.class).size());
        }
    }

    @Test
    void unexpectedFailureReturnsSafeProblemDetails() throws Exception {
        BookService service = mock(BookService.class);
        when(service.get(1)).thenThrow(new IllegalStateException("simulated private failure"));
        var mvc = MockMvcBuilders.standaloneSetup(new BookController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred. Please try again later."))
                .andExpect(jsonPath("$.instance").value("/api/v1/books/1"))
                .andExpect(jsonPath("$.trace").doesNotExist())
                .andExpect(jsonPath("$.fieldErrors").doesNotExist());
    }
}
