package com.hcl.day32.controller;

import com.hcl.day32.dto.BookRequest;
import com.hcl.day32.dto.BookResponse;
import com.hcl.day32.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService service;

    @GetMapping
    public List<BookResponse> list() { return service.list(); }

    @GetMapping("/{id}")
    public BookResponse get(@PathVariable long id) { return service.get(id); }

    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest body) {
        var saved = service.save(null, body);
        return ResponseEntity.created(URI.create("/api/books/" + saved.id())).body(saved);
    }

    @PutMapping("/{id}")
    public BookResponse replace(@PathVariable long id, @Valid @RequestBody BookRequest body) {
        return service.save(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Derived query: author contains text, ignoring case")
    public List<BookResponse> author(@RequestParam @NotBlank String author) { return service.byAuthor(author); }

    @GetMapping("/search/title")
    public List<BookResponse> title(@RequestParam @NotBlank String title) { return service.byTitle(title); }

    @GetMapping("/isbn/{isbn}")
    public BookResponse isbn(@PathVariable String isbn) { return service.byIsbn(isbn); }

    @GetMapping("/priced-above")
    @Operation(summary = "JPQL: price strictly greater than amount")
    public List<BookResponse> price(@RequestParam BigDecimal amount) { return service.above(amount); }

    @GetMapping("/native")
    @Operation(summary = "Native SQL: exact author name, ignoring case")
    public List<BookResponse> exact(@RequestParam @NotBlank String author) { return service.exact(author); }
}
