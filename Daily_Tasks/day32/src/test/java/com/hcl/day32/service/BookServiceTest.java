package com.hcl.day32.service;

import com.hcl.day32.exception.ResourceNotFoundException;
import com.hcl.day32.repository.BookRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookServiceTest {
    @Test
    void missingIdCannotBeDeleted() {
        var repository = mock(BookRepository.class);
        var service = new BookService(repository);
        assertThrows(ResourceNotFoundException.class, () -> service.delete(999L));
        verify(repository, never()).delete(any());
    }
}
