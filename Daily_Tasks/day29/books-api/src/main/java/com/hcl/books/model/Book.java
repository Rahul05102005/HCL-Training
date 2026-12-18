package com.hcl.books.model;

import java.math.BigDecimal;

public class Book {
    private final long id;
    private String title;
    private Author author;
    private String category;
    private BigDecimal price;
    private int publishedYear;

    public Book(long id, String title, Author author, String category, BigDecimal price, int publishedYear) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
        this.publishedYear = publishedYear;
    }

    public long id() { return id; }
    public String title() { return title; }
    public Author author() { return author; }
    public String category() { return category; }
    public BigDecimal price() { return price; }
    public int publishedYear() { return publishedYear; }

    public void update(String title, Author author, String category, BigDecimal price, int publishedYear) {
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
        this.publishedYear = publishedYear;
    }

    public void patch(String title, Author author, String category, BigDecimal price, Integer publishedYear) {
        if (title != null) this.title = title;
        if (author != null) this.author = author;
        if (category != null) this.category = category;
        if (price != null) this.price = price;
        if (publishedYear != null) this.publishedYear = publishedYear;
    }
}
