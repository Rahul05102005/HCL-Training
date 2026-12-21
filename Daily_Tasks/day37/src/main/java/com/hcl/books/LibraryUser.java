package com.hcl.books;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="library_users")
@Getter
@NoArgsConstructor(access=AccessLevel.PROTECTED)
public class LibraryUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(length=50, nullable=false, unique=true)
    private String username;
    @Column(name="password_hash", length=100, nullable=false)
    private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(length=12, nullable=false)
    private Role role;

    public enum Role { USER, ADMIN }

    LibraryUser(String username, String passwordHash, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }
}
