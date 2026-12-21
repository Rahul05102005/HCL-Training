package com.hcl.day33.dto;

public record BorrowResponse(long recordId, long bookId, String borrower, int availableCopies, long version) {}
