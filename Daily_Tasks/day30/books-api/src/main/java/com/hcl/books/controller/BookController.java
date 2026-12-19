package com.hcl.books.controller;

import com.hcl.books.dto.BookRequest;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.dto.BookUpdateRequest;
import com.hcl.books.service.BookService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/v1/books", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
public class BookController {
    private final BookService books;

    public BookController(BookService books) {
        this.books = books;
    }

    @GetMapping
    public ResponseEntity<List<BookResponse>> list() {
        return ResponseEntity.ok(books.list());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> get(@PathVariable long id) {
        return ResponseEntity.ok(books.get(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<BookResponse>> search(@RequestParam String title) {
        return ResponseEntity.ok(books.search(title));
    }

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
        BookResponse book = books.create(request);
        return ResponseEntity.created(URI.create("/api/v1/books/" + book.id())).body(book);
    }

    @PutMapping(path = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<BookResponse> replace(@PathVariable long id, @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(books.replace(id, request));
    }

    @PatchMapping(path = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<BookResponse> update(@PathVariable long id, @Valid @RequestBody BookUpdateRequest request) {
        return ResponseEntity.ok(books.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        books.delete(id);
        return ResponseEntity.noContent().build();
    }
}
