package com.hcl.books.dto;

import java.math.BigDecimal;

public record BookResponse(long id, String title, String author, String category,
                          BigDecimal price, Integer publishedYear) {
}
