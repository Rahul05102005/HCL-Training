package com.hcl.day33.exception;

public class BorrowException extends RuntimeException {
    public BorrowException(String reason) { super(reason); }
}
