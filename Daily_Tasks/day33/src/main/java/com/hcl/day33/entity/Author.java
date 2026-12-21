package com.hcl.day33.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity
@Table(name="authors")
@Getter
@NoArgsConstructor
public class Author {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=120)
    private String name;
    @Column(nullable=false, unique=true, length=150)
    private String email;

    @OneToMany(mappedBy="author", fetch=FetchType.LAZY, cascade=CascadeType.PERSIST)
    @OrderBy("id")
    private List<Book> books = new ArrayList<>();

    public Author(String name, String email) {
        this.name = name;
        this.email = email;
    }
}
