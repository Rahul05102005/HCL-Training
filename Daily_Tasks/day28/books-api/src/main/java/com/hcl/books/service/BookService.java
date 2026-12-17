package com.hcl.books.service;

import com.hcl.books.dto.BookRequest;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.dto.BookUpdateRequest;
import com.hcl.books.model.Book;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookService {
    private final Map<Long, Book> books = new LinkedHashMap<>();
    private long nextId = 1;

    public synchronized List<BookResponse> list() {
        return books.values().stream().map(this::toResponse).toList();
    }

    public synchronized BookResponse get(long id) {
        return toResponse(find(id));
    }

    public synchronized List<BookResponse> search(String title) {
        if (title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search title must not be blank");
        }
        String query = title.strip().toLowerCase(Locale.ROOT);
        return books.values().stream()
                .filter(book -> book.title().toLowerCase(Locale.ROOT).contains(query))
                .map(this::toResponse)
                .toList();
    }

    public synchronized BookResponse create(BookRequest request) {
        BookResponse response = save(nextId, request);
        nextId++;
        return response;
    }

    public synchronized BookResponse replace(long id, BookRequest request) {
        find(id);
        return save(id, request);
    }

    public synchronized BookResponse update(long id, BookUpdateRequest request) {
        Book current = find(id);
        return save(id, new BookRequest(
                Objects.requireNonNullElse(request.title(), current.title()),
                Objects.requireNonNullElse(request.author(), current.author()),
                Objects.requireNonNullElse(request.category(), current.category()),
                Objects.requireNonNullElse(request.price(), current.price()),
                Objects.requireNonNullElse(request.publishedYear(), current.publishedYear())));
    }

    public synchronized void delete(long id) {
        find(id);
        books.remove(id);
    }

    private Book find(long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }
        return book;
    }

    private BookResponse save(long id, BookRequest request) {
        if (isBlank(request.title()) || isBlank(request.author()) || isBlank(request.category())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title, author and category are required");
        }
        if (request.price() == null || request.price().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Price must be zero or greater");
        }
        Integer year = request.publishedYear();
        if (year == null || year < 1 || year > Year.now().getValue()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Published year must be between 1 and the current year");
        }
        Book book = new Book(id, request.title().strip(), request.author().strip(),
                request.category().strip(), request.price(), year);
        books.put(id, book);
        return toResponse(book);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(book.id(), book.title(), book.author(), book.category(),
                book.price(), book.publishedYear());
    }
}
