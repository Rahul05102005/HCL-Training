package com.hcl.studentrecords;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** A small menu-based application for managing student records. */
public class StudentRecordApp {
    private final List<Student> students = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new StudentRecordApp().run();
    }

    private void run() {
        boolean running = true;
        System.out.println("Student Record Application - Student Portal and Directory");

        while (running) {
            System.out.println("\n1. Add student");
            System.out.println("2. Display all students");
            System.out.println("3. Search by student ID");
            System.out.println("4. Show student count");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> addStudent();
                case "2" -> displayStudents();
                case "3" -> searchStudent();
                case "4" -> showStudentCount();
                case "5" -> running = false;
                default -> System.out.println("Please choose an option from 1 to 5.");
            }
        }

        System.out.println("Goodbye.");
    }

    private void addStudent() {
        int id = readInteger("Student ID: ");
        if (findStudent(id) != null) {
            System.out.println("A student with that ID already exists.");
            return;
        }

        System.out.print("Student name: ");
        String name = scanner.nextLine().trim();
        while (name.isEmpty()) {
            System.out.print("Name cannot be empty. Student name: ");
            name = scanner.nextLine().trim();
        }

        double marks = readMarks();
        students.add(new Student(id, name, marks));
        System.out.println("Student added successfully.");
    }

    private void displayStudents() {
        if (students.isEmpty()) {
            System.out.println("There are no student records yet.");
            return;
        }

        System.out.println("\nStudent Records");
        for (Student student : students) {
            System.out.println(student);
        }
    }

    private void showStudentCount() {
        System.out.println("Total student records: " + students.size());
    }

    private void searchStudent() {
        int id = readInteger("Enter the student ID to search: ");
        Student student = findStudent(id);
        if (student == null) {
            System.out.println("No student found with ID " + id + ".");
        } else {
            System.out.println("Student found: " + student);
        }
    }

    private Student findStudent(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        return null;
    }

    private int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private double readMarks() {
        while (true) {
            System.out.print("Marks (0-100): ");
            try {
                double marks = Double.parseDouble(scanner.nextLine().trim());
                if (Double.isFinite(marks) && marks >= 0 && marks <= 100) {
                    return marks;
                }
            } catch (NumberFormatException ignored) {
                // Show the same helpful prompt for text and out-of-range values.
            }
            System.out.println("Enter a number from 0 to 100.");
        }
    }
}

