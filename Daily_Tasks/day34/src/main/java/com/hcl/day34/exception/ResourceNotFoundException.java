package com.hcl.day34.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(long id) {
        super("Product " + id + " was not found");
    }
}
