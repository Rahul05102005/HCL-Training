package com.hcl.books;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class CatalogController {
    private final BookRepository books;

    @GetMapping("/books/available-count")
    public long availableTitles() {
        return books.availableTitles();
    }
}
