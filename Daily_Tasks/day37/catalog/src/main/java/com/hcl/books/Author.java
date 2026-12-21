package com.hcl.books;

import jakarta.persistence.*;

@Entity
@Table(name="authors")
public class Author {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    Long id;
    @Column(nullable=false, unique=true, length=120) String name;
    @OneToMany(mappedBy="author", cascade=CascadeType.PERSIST) java.util.List<Book> books = new java.util.ArrayList<>();
}
