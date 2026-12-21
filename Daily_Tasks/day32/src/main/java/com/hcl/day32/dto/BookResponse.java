package com.hcl.day32.dto;

import com.hcl.day32.entity.Book;
import java.math.BigDecimal;

public record BookResponse(Long id, String title, String author, String isbn, BigDecimal price) {
    public static BookResponse from(Book row) {
        return new BookResponse(row.getId(), row.getTitle(), row.getAuthor(), row.getIsbn(), row.getPrice());
    }
}
