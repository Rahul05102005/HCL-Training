package com.hcl.day33.service;

import com.hcl.day33.dto.*;
import com.hcl.day33.entity.Book;
import com.hcl.day33.exception.ResourceNotFoundException;
import com.hcl.day33.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class BookService {
    private final BookRepository books;
    private final AuthorService authors;

    public Book find(long id) {
        return books.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book not found"));
    }

    public BookResponse get(long id) { return BookResponse.from(find(id)); }

    private Sort order(String field, String direction) {
        if (!Set.of("title","id","isbn","availableCopies","price").contains(field)) {
            throw new IllegalArgumentException("Unsupported sort field");
        }
        var sort = Sort.by(Sort.Direction.fromOptionalString(direction)
                .orElseThrow(() -> new IllegalArgumentException("Use asc or desc")), field);
        return field.equals("id") ? sort : sort.and(Sort.by("id"));
    }

    public List<BookResponse> list(String field, String direction) {
        return books.findAllBy(order(field,direction)).stream().map(BookResponse::from).toList();
    }

    public BookPage page(int page, int size, String field, String direction) {
        Pageable request = PageRequest.of(page, size, order(field,direction));
        return BookPage.from(books.findAllBy(request).map(BookResponse::from));
    }

    @Transactional
    public BookResponse save(Long id, BookRequest input) {
        Book book = id == null ? new Book() : find(id);
        if (id != null) {
            if (input.version() == null) throw new IllegalArgumentException("Supply the current version");
            if (input.version() != book.getVersion()) throw new OptimisticLockingFailureException("Stale book");
        }
        book.apply(input, authors.find(input.authorId()));
        return BookResponse.from(books.saveAndFlush(book));
    }

    @Transactional
    public void delete(long id) {
        var book = find(id);
        book.getAuthor().getBooks().remove(book);
        books.delete(book);
        books.flush();
    }
}
