package com.sportx.core.domain;

/** Shared contact information and role contract for people in a tournament. */
public abstract class Person extends BaseEntity {
    private final String name;
    private final String email;
    private final String phone;

    protected Person(Long id, String name, String email, String phone) {
        super(id);
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Person name cannot be blank");
        }
        this.name = name.trim();
        this.email = email;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public abstract String getRoleTitle();
}
