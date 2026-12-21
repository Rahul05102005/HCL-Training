package com.hcl.books;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService service;

    @GetMapping
    Page<BookView> list(@RequestParam(defaultValue="") String author, Pageable page) {
        return service.list(author, page.getSort().isSorted() ? page :
                PageRequest.of(page.getPageNumber(), page.getPageSize(), Sort.by("title", "id")));
    }

    @GetMapping("/{id}")
    BookView get(@PathVariable long id) { return service.get(id); }

    @PostMapping
    @ResponseStatus(CREATED)
    BookView create(@Valid @RequestBody BookInput input) { return service.save(null, input); }

    @PutMapping("/{id}")
    BookView update(@PathVariable long id, @Valid @RequestBody BookInput input) {
        return service.save(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    void delete(@PathVariable long id) { service.delete(id); }

    @ExceptionHandler({org.springframework.dao.DataIntegrityViolationException.class,
            org.springframework.dao.OptimisticLockingFailureException.class})
    @ResponseStatus(CONFLICT)
    String conflict() { return "Duplicate loan, linked record or concurrent update"; }
}
