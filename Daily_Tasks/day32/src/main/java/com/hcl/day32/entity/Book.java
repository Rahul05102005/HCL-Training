package com.hcl.day32.entity;

import com.hcl.day32.dto.BookRequest;
import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "books")
@Getter
@NoArgsConstructor
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=120)
    private String title;
    @Column(nullable=false, length=100)
    private String author;

    @Column(nullable=false, unique=true, length=13)
    private String isbn;
    @Column(nullable=false, precision=10, scale=2)
    private BigDecimal price;

    public void apply(BookRequest request) {
        title = request.title().strip();
        author = request.author().strip();
        isbn = request.isbn();
        price = request.price();
    }
}
