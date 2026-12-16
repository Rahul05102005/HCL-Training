package com.sportx.core.domain;

/** A match official who tracks the number of matches officiated. */
public class Referee extends Person {
    private final String certification;
    private final int yearsExperience;
    private int matchesOfficiated;

    public Referee(Long id, String name, String email, String phone,
                   String certification, int yearsExperience) {
        super(id, name, email, phone);
        this.certification = certification;
        this.yearsExperience = yearsExperience;
    }

    public String getCertification() { return certification; }
    public int getYearsExperience() { return yearsExperience; }
    public int getMatchesOfficiated() { return matchesOfficiated; }

    public void incrementMatchesOfficiated() { matchesOfficiated++; }

    @Override
    public String getRoleTitle() { return "Official Referee"; }

    @Override
    public String toString() {
        return "%s (%s, %d years experience)".formatted(getName(), certification, yearsExperience);
    }
}
