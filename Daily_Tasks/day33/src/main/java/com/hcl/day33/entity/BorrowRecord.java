package com.hcl.day33.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="borrow_records")
@Getter
@NoArgsConstructor
public class BorrowRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="book_id")
    private Book book;
    @Column(length=100,nullable=false)
    private String borrower;

    public BorrowRecord(Book book, String borrower) {
        this.book = book;
        this.borrower = borrower;
    }
}
