package com.hcl.day32.repository;

import com.hcl.day32.dto.BookRequest;
import com.hcl.day32.entity.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BookRepositoryTest {
    @Autowired BookRepository books;

    @Test
    void crud() {
        var row = new Book();
        row.apply(new BookRequest("North", "Kim", "1234567890", BigDecimal.TEN));
        long id = books.saveAndFlush(row).getId();
        assertEquals("North", books.findById(id).orElseThrow().getTitle());
        row.apply(new BookRequest("South", "Kim", "1234567890", BigDecimal.ONE));
        books.saveAndFlush(row);
        assertEquals("South", books.findByIsbn("1234567890").orElseThrow().getTitle());
        books.deleteById(id);
        assertFalse(books.existsById(id));
    }

    @Test
    void derivedQueries() {
        assertEquals(2, books.findByAuthorContainingIgnoreCase("AuSt").size());
        assertEquals("Frankenstein", books.findByTitleContainingIgnoreCase("STEIN").getFirst().getTitle());
        assertEquals("Emma", books.findByIsbn("9780141439587").orElseThrow().getTitle());
    }

    @Test
    void jpqlExcludesEqualPrice() {
        var result = books.pricedAbove(new BigDecimal("299"));
        assertEquals(1, result.size());
        assertEquals("Frankenstein", result.getFirst().getTitle());
    }

    @Test
    void nativeRequiresFullName() {
        assertEquals(2, books.byExactAuthor("JANE AUSTEN").size());
        assertTrue(books.byExactAuthor("Austen").isEmpty());
    }
}
