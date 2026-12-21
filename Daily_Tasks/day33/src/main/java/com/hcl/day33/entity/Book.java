package com.hcl.day33.entity;

import com.hcl.day33.dto.BookRequest;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name="books")
@Getter
@NoArgsConstructor
public class Book {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false,length=120)
    private String title;
    @Column(nullable=false,length=13,unique=true)
    private String isbn;
    @Column(nullable=false,precision=10,scale=2)
    private BigDecimal price;
    @Column(name="available_copies",nullable=false)
    private int availableCopies;
    @Version
    private long version;

    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="author_id",nullable=false)
    private Author author;

    public void apply(BookRequest input, Author owner) {
        title = input.title().strip();
        isbn = input.isbn();
        price = input.price();
        availableCopies = input.availableCopies();
        if (author != owner) {
            if (author != null) author.getBooks().remove(this);
            author = owner;
            owner.getBooks().add(this);
        }
    }

    public void takeCopy() {
        if (availableCopies == 0) throw new com.hcl.day33.exception.BorrowException("No copies available");
        availableCopies--;
    }
}
