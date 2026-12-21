package com.hcl.day33;

import com.hcl.day33.entity.Book;
import com.hcl.day33.exception.BorrowException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BookTest {
    @Test
    void inventoryNeverGoesNegative() {
        Book book = new Book();
        assertThrows(BorrowException.class, book::takeCopy);
        assertEquals(0, book.getAvailableCopies());
    }
}
