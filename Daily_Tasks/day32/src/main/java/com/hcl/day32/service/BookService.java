package com.hcl.day32.service;

import com.hcl.day32.dto.BookRequest;
import com.hcl.day32.dto.BookResponse;
import com.hcl.day32.entity.Book;
import com.hcl.day32.repository.BookRepository;
import com.hcl.day32.exception.ResourceNotFoundException;
import java.util.List;
import java.math.BigDecimal;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class BookService {
    private final BookRepository repository;

    private Book find(long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book " + id + " not found"));
    }

    public List<BookResponse> list() {
        return repository.findAll(Sort.by("id")).stream().map(BookResponse::from).toList();
    }

    public BookResponse get(long id) {
        return BookResponse.from(find(id));
    }

    private List<BookResponse> map(List<Book> books) {
        return books.stream().map(BookResponse::from).toList();
    }

    public List<BookResponse> byAuthor(String author) {
        return map(repository.findByAuthorContainingIgnoreCase(author.strip()));
    }

    public List<BookResponse> byTitle(String title) {
        return map(repository.findByTitleContainingIgnoreCase(title.strip()));
    }

    public BookResponse byIsbn(String isbn) {
        return repository.findByIsbn(isbn).map(BookResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("ISBN not found"));
    }

    public List<BookResponse> above(BigDecimal amount) {
        return map(repository.pricedAbove(amount));
    }

    public List<BookResponse> exact(String author) {
        return map(repository.byExactAuthor(author.strip()));
    }

    @Transactional
    public BookResponse save(Long id, BookRequest request) {
        var row = id == null ? new Book() : find(id);
        row.apply(request);
        return BookResponse.from(repository.save(row));
    }

    @Transactional
    public void delete(long id) {
        repository.delete(find(id));
    }
}
