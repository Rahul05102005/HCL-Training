package com.hcl.student;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            showMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> addStudent();
                case "2" -> viewStudents();
                case "3" -> searchStudent();
                case "0" -> running = false;
                default -> System.out.println("Please choose 0, 1, 2, or 3.");
            }
            System.out.println();
        }
        System.out.println("Goodbye.");
    }

    private static void showMenu() {
        System.out.println("=== Student Records App ===");
        System.out.println("1. Add student");
        System.out.println("2. View all students");
        System.out.println("3. Search by ID");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addStudent() {
        System.out.print("Student ID: ");
        String id = scanner.nextLine().trim();
        if (id.isEmpty()) {
            System.out.println("Student ID cannot be empty.");
            return;
        }
        if (findStudent(id) != null) {
            System.out.println("A student with that ID already exists.");
            return;
        }

        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        System.out.print("Marks (0-100): ");
        try {
            double marks = Double.parseDouble(scanner.nextLine().trim());
            if (!Double.isFinite(marks) || marks < 0 || marks > 100) {
                System.out.println("Marks must be between 0 and 100.");
                return;
            }
            students.add(new Student(id, name, marks));
            System.out.println("Student added.");
        } catch (NumberFormatException exception) {
            System.out.println("Please enter marks as a number.");
        }
    }

    private static void viewStudents() {
        if (students.isEmpty()) {
            System.out.println("No students have been registered yet.");
            return;
        }
        System.out.println("Registered students:");
        for (Student student : students) {
            System.out.println(student);
        }
    }

    private static void searchStudent() {
        System.out.print("Enter student ID: ");
        String id = scanner.nextLine().trim();
        Student student = findStudent(id);
        if (student == null) {
            System.out.println("No student found with ID " + id + ".");
        } else {
            System.out.println(student);
        }
    }

    private static Student findStudent(String id) {
        for (Student student : students) {
            if (student.getId().equalsIgnoreCase(id)) {
                return student;
            }
        }
        return null;
    }
}


