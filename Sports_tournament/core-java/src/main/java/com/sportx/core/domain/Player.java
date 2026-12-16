package com.sportx.core.domain;

/** A registered athlete with team, jersey, and eligibility details. */
public class Player extends Person {
    private final Long teamId;
    private final int jerseyNumber;
    private final String studentId;
    private final int age;
    private final String position;
    private final boolean eligible;

    public Player(Long id, String name, String email, String phone, Long teamId,
                  int jerseyNumber, String studentId, int age, String position, boolean eligible) {
        super(id, name, email, phone);
        this.teamId = teamId;
        this.jerseyNumber = jerseyNumber;
        this.studentId = studentId;
        this.age = age;
        this.position = position;
        this.eligible = eligible;
    }

    public Long getTeamId() { return teamId; }
    public int getJerseyNumber() { return jerseyNumber; }
    public String getStudentId() { return studentId; }
    public int getAge() { return age; }
    public String getPosition() { return position; }
    public boolean isEligible() { return eligible; }

    @Override
    public String getRoleTitle() { return "Student Athlete"; }

    @Override
    public String toString() {
        return "%s (#%d, %s)".formatted(getName(), jerseyNumber, position);
    }
}
