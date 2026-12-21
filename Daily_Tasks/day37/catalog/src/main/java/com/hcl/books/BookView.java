package com.hcl.books;

public record BookView(Long id, String title, String author, int copies, long version) {
    static BookView of(Book book) {
        return new BookView(book.id, book.title, book.author.name, book.copies, book.version);
    }
}
