package com.hcl.assignment4;

import java.util.Arrays;

/** Runs the student-mark average example. */
public class GradeCalculatorApp {
    public static void main(String[] args) {
        int[] marks = {80, 90, 75};
        double average = GradeCalculator.calculateAverage(marks);

        System.out.println("Student marks: " + Arrays.toString(marks));
        System.out.printf("Average marks: %.2f%n", average);
    }
}
