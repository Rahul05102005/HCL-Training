package com.hcl.day33.controller;

import com.hcl.day33.dto.*;
import com.hcl.day33.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/books")
public class BookController {
    private final BookService books;
    private final BorrowService loans;

    @GetMapping
    public List<BookResponse> list(@RequestParam(defaultValue="id") String sortBy,
                                   @RequestParam(defaultValue="asc") String direction) {
        return books.list(sortBy, direction);
    }

    @GetMapping("/page")
    public BookPage page(@RequestParam(defaultValue="0") @Min(0) int page,
                         @RequestParam(defaultValue="5") @Min(1) @Max(100) int size,
                         @RequestParam(defaultValue="title") String sortBy,
                         @RequestParam(defaultValue="asc") String direction) {
        return books.page(page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public BookResponse get(@PathVariable long id) { return books.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse create(@Valid @RequestBody BookRequest input) { return books.save(null, input); }

    @PutMapping("/{id}")
    public BookResponse update(@PathVariable long id, @Valid @RequestBody BookRequest input) {
        return books.save(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) { books.delete(id); }

    public record BorrowRequest(@NotBlank @Size(max=100) String borrower) {}

    @PostMapping("/{id}/borrow")
    @ResponseStatus(HttpStatus.CREATED)
    public BorrowResponse borrow(@PathVariable long id, @Valid @RequestBody BorrowRequest body,
                                 @RequestParam(defaultValue="false") boolean failAfterFlush) {
        return loans.borrow(id, body.borrower(), failAfterFlush);
    }
}
