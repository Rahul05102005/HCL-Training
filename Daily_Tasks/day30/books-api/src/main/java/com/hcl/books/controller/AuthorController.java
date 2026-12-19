package com.hcl.books.controller;

import com.hcl.books.dto.AuthorRequest;
import com.hcl.books.dto.AuthorResponse;
import com.hcl.books.dto.NestedBookRequest;
import jakarta.validation.Valid;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.service.BookService;
import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/v1/authors", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
public class AuthorController {
    private final BookService books;

    public AuthorController(BookService books) {
        this.books = books;
    }

    @GetMapping
    public List<AuthorResponse> list() {
        return books.listAuthors();
    }

    @GetMapping("/{authorId}")
    public AuthorResponse get(@PathVariable long authorId) {
        return books.getAuthor(authorId);
    }

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<AuthorResponse> create(@Valid @RequestBody AuthorRequest request) {
        AuthorResponse author = books.createAuthor(request);
        return ResponseEntity.created(URI.create("/api/v1/authors/" + author.id())).body(author);
    }

    @GetMapping("/{authorId}/books")
    public List<BookResponse> listBooks(@PathVariable long authorId) {
        return books.listByAuthor(authorId);
    }

    @PostMapping(path = "/{authorId}/books", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<BookResponse> createBook(@PathVariable long authorId, @Valid @RequestBody NestedBookRequest request) {
        BookResponse book = books.createForAuthor(authorId, request);
        return ResponseEntity.created(URI.create("/api/v1/books/" + book.id())).body(book);
    }
}
