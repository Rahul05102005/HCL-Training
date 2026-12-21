package com.hcl.day31.dto;

import com.hcl.day31.model.Book;
import java.math.BigDecimal;

public record BookResponse(Long id, String title, String author, String isbn, BigDecimal price) {
    public static BookResponse from(Book row) {
        return new BookResponse(row.getId(), row.getTitle(), row.getAuthor(), row.getIsbn(), row.getPrice());
    }
}
