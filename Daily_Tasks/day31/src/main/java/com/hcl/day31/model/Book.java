package com.hcl.day31.model;

import com.hcl.day31.dto.BookRequest;
import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=120)
    private String title;
    @Column(nullable=false)
    private String author;

    @Column(nullable=false, length=13)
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
