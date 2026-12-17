package com.hcl.books.model;

import java.math.BigDecimal;

public record Book(long id, String title, String author, String category,
                          BigDecimal price, Integer publishedYear) {
}
