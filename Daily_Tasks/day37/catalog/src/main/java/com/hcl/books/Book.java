package com.hcl.books;

import jakarta.persistence.*;

@Entity
@Table(name="books")
public class Book {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    Long id;
    @Column(nullable=false, length=150) String title;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="author_id") Author author;
    int copies;
    @Version long version;
}
