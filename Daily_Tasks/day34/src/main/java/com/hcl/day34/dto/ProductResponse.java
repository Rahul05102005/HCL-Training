package com.hcl.day34.dto;

import com.hcl.day34.entity.Product;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(Long id, String name, String description, String category,
                              BigDecimal price, Integer quantity, LocalDateTime createdAt,
                              LocalDateTime updatedAt) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getCategory(),
                p.getPrice(), p.getQuantity(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
