package com.hcl.solidpatterns.builder;
public final class StudentProfile {
    private final String studentId, name, email, department;
    private final int age;
    private StudentProfile(Builder b) { studentId = b.studentId; name = b.name; email = b.email; department = b.department; age = b.age; }
    public String studentId() { return studentId; }
    public String name() { return name; }
    public String email() { return email; }
    public String department() { return department; }
    public int age() { return age; }
    @Override public String toString() { return "StudentProfile[id=" + studentId + ", name=" + name + ", email=" + email + ", department=" + department + ", age=" + age + "]"; }
    public static class Builder {
        private final String studentId, name;
        private String email = "Not provided", department = "Undeclared";
        private int age;
        public Builder(String studentId, String name) { this.studentId = studentId; this.name = name; }
        public Builder email(String value) { email = value; return this; }
        public Builder department(String value) { department = value; return this; }
        public Builder age(int value) { age = value; return this; }
        public StudentProfile build() {
            if (studentId == null || studentId.isBlank() || name == null || name.isBlank()) throw new IllegalArgumentException("Student ID and name are required");
            if (age < 0 || age > 120) throw new IllegalArgumentException("Age must be between 0 and 120");
            return new StudentProfile(this);
        }
    }
}
