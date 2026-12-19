package com.hcl.books.dto;

import java.math.BigDecimal;

public record BookResponse(long id, String title, String author, long authorId, String category,
                          BigDecimal price, Integer publishedYear, String isbn) {
}
