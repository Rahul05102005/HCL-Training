package com.hcl.day32.exception;

public record ApiError(int status, String error, String message, String path) {}
