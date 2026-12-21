package com.hcl.books;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
@RequiredArgsConstructor
public class BookService {
    private final BookRepository books;
    private final AuthorRepository authors;

    private Book find(long id) {
        return books.details(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    @Transactional(readOnly=true)
    public BookView get(long id) { return BookView.of(find(id)); }

    @Transactional(readOnly=true)
    public Page<BookView> list(String author, Pageable page) {
        return books.findByAuthorNameContainingIgnoreCase(author, page).map(BookView::of);
    }

    public BookView save(Long id, BookInput input) {
        Book book = id == null ? new Book() : find(id);
        book.author = authors.findByName(input.author()).orElseGet(() -> {
            Author author = new Author();
            author.name = input.author();
            return authors.save(author);
        });
        book.title = input.title();
        book.copies = input.copies();
        return BookView.of(books.saveAndFlush(book));
    }

    public void delete(long id) { books.delete(find(id)); }

}
