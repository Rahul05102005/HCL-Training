package com.hcl.books.service;

import com.hcl.books.dto.BookRequest;
import com.hcl.books.dto.NestedBookRequest;
import com.hcl.books.exception.ResourceNotFoundException;
import com.hcl.books.dto.AuthorRequest;
import com.hcl.books.dto.AuthorResponse;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.dto.BookUpdateRequest;
import com.hcl.books.model.Book;
import com.hcl.books.model.Author;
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
    private final Map<Long, Author> authors = new LinkedHashMap<>();
    private long nextId = 1;
    private long nextAuthorId = 1;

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
        validate(request);
        return addBook(request, resolveAuthor(request.author()));
    }

    public synchronized BookResponse replace(long id, BookRequest request) {
        Book current = find(id);
        validate(request);
        current.update(request.title().strip(), resolveAuthor(request.author()), request.category().strip(),
                request.price(), request.publishedYear(), request.isbn().strip());
        return toResponse(current);
    }

    public synchronized BookResponse update(long id, BookUpdateRequest request) {
        Book current = find(id);
        BookRequest merged = new BookRequest(
                Objects.requireNonNullElse(request.title(), current.title()),
                Objects.requireNonNullElse(request.author(), current.author().name()),
                Objects.requireNonNullElse(request.category(), current.category()),
                Objects.requireNonNullElse(request.price(), current.price()),
                Objects.requireNonNullElse(request.publishedYear(), current.publishedYear()),
                Objects.requireNonNullElse(request.isbn(), current.isbn()));
        validate(merged);
        Author author = request.author() == null ? null : resolveAuthor(request.author());
        current.patch(request.title() == null ? null : merged.title().strip(), author,
                request.category() == null ? null : merged.category().strip(),
                request.price(), request.publishedYear(), request.isbn() == null ? null : request.isbn().strip());
        return toResponse(current);
    }

    public synchronized void delete(long id) {
        find(id);
        books.remove(id);
    }

    private Book find(long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
        return book;
    }

    public synchronized List<AuthorResponse> listAuthors() {
        return authors.values().stream().map(this::toAuthorResponse).toList();
    }

    public synchronized AuthorResponse getAuthor(long id) {
        return toAuthorResponse(findAuthor(id));
    }

    public synchronized AuthorResponse createAuthor(AuthorRequest request) {
        if (isBlank(request.name())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Author name is required");
        }
        if (lookupAuthor(request.name()) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Author already exists");
        }
        return toAuthorResponse(resolveAuthor(request.name()));
    }

    public synchronized List<BookResponse> listByAuthor(long id) {
        findAuthor(id);
        return books.values().stream().filter(book -> book.author().id() == id)
                .map(this::toResponse).toList();
    }

    public synchronized BookResponse createForAuthor(long id, NestedBookRequest request) {
        Author author = findAuthor(id);
        if (request.author() != null && !author.name().equalsIgnoreCase(request.author().strip())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Author must match the URL");
        }
        BookRequest nested = new BookRequest(request.title(), author.name(), request.category(),
                request.price(), request.publishedYear(), request.isbn());
        validate(nested);
        return addBook(nested, author);
    }

    private Author findAuthor(long id) {
        Author author = authors.get(id);
        if (author == null) {
            throw new ResourceNotFoundException("Author not found with id: " + id);
        }
        return author;
    }

    private Author lookupAuthor(String name) {
        return authors.values().stream().filter(author -> author.name().equalsIgnoreCase(name.strip()))
                .findFirst().orElse(null);
    }

    private Author resolveAuthor(String name) {
        Author author = lookupAuthor(name);
        if (author == null) {
            author = new Author(nextAuthorId++, name.strip());
            authors.put(author.id(), author);
        }
        return author;
    }

    private BookResponse addBook(BookRequest request, Author author) {
        Book book = new Book(nextId++, request.title().strip(), author, request.category().strip(),
                request.price(), request.publishedYear(), request.isbn().strip());
        books.put(book.id(), book);
        return toResponse(book);
    }

    private void validate(BookRequest request) {
        if (isBlank(request.title()) || isBlank(request.author()) || isBlank(request.category())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title, author and category are required");
        }
        if (request.price() == null || request.price().signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        Integer year = request.publishedYear();
        if (year == null || year < 1 || year > Year.now().getValue()) {
            throw new IllegalArgumentException("Published year must be between 1 and the current year");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(book.id(), book.title(), book.author().name(), book.author().id(), book.category(),
                book.price(), book.publishedYear(), book.isbn());
    }

    private AuthorResponse toAuthorResponse(Author author) {
        return new AuthorResponse(author.id(), author.name());
    }
}
