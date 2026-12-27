package com.hcl.assignment8.service;

import com.hcl.assignment8.domain.GradeResult;
import org.springframework.stereotype.Component;

@Component
public class GradeCalculator {
    public GradeResult calculate(int marks) {
        validateMarks(marks);
        String grade;
        if (marks >= 90) {
            grade = "A";
        } else if (marks >= 75) {
            grade = "B";
        } else if (marks >= 50) {
            grade = "C";
        } else {
            grade = "F";
        }
        return new GradeResult(marks, grade, marks >= 50);
    }

    private void validateMarks(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
    }
}
