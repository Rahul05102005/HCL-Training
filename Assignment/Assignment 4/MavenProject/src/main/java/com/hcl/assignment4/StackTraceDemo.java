package com.hcl.assignment4;

/** A small example that deliberately triggers a NullPointerException. */
public class StackTraceDemo {
    public static void main(String[] args) {
        countNameCharacters(null);
    }

    static int countNameCharacters(String studentName) {
        return studentName.length();
    }
}
