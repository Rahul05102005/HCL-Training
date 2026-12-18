package com.hcl.books.dto;

import java.math.BigDecimal;

public record BookRequest(String title, String author, String category,
                          BigDecimal price, Integer publishedYear) {
}
