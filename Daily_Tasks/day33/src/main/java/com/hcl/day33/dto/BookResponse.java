package com.hcl.day33.dto;

import com.hcl.day33.entity.Book;
import java.math.BigDecimal;

public record BookResponse(Long id, String title, String isbn, BigDecimal price, int availableCopies,
                           Long authorId, String authorName, long version) {
    public static BookResponse from(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getIsbn(), b.getPrice(), b.getAvailableCopies(),
                b.getAuthor().getId(), b.getAuthor().getName(), b.getVersion());
    }
}
