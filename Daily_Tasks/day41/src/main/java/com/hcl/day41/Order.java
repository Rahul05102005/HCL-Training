package com.hcl.day41;

import java.util.Objects;

public record Order(String id, String customerEmail, int totalCents) {
    public Order {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Order id is required");
        }
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException("Customer email is required");
        }
        if (totalCents <= 0) {
            throw new IllegalArgumentException("Order total must be positive");
        }
    }
}
