package com.hcl.assignment7.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "app_users", uniqueConstraints = @UniqueConstraint(name = "uk_app_users_username", columnNames = "username"))
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 50) private String username;
    @Column(nullable = false) private String passwordHash;
    @Column(nullable = false, length = 20) private String role;

    protected AppUser() {}
    public AppUser(String username, String passwordHash, String role) { this.username = username; this.passwordHash = passwordHash; this.role = role; }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
}
