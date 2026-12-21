package com.hcl.day33.exception;

public record ApiError(int status, String error, String message, String path) {}
