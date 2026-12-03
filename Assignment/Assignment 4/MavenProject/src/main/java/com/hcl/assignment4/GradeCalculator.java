package com.hcl.assignment4;

/** Calculates a simple average for a list of student marks. */
public final class GradeCalculator {
    private GradeCalculator() {
    }

    public static double calculateAverage(int[] marks) {
        if (marks == null) {
            throw new IllegalArgumentException("Marks cannot be null.");
        }
        if (marks.length == 0) {
            throw new IllegalArgumentException("At least one mark is required.");
        }

        int totalMarks = 0;
        for (int mark : marks) {
            totalMarks += mark;
        }

        double average = (double) totalMarks / marks.length;
        return average;
    }
}
