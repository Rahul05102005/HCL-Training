package com.hcl.day31.controller;

import com.hcl.day31.dto.BookRequest;
import com.hcl.day31.exception.ApiError;
import com.hcl.day31.dto.BookResponse;
import com.hcl.day31.service.BookService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books", description = "Manage the practice library. Two books are loaded at startup.")
public class BookController {
    private static final String INPUT = "{\"title\":\"Emma\",\"author\":\"Jane Austen\",\"isbn\":\"9780141439587\",\"price\":299}";
    private static final String BOOK = "{\"id\":1,\"title\":\"Emma\",\"author\":\"Jane Austen\",\"isbn\":\"9780141439587\",\"price\":299}";

    private static final String ERROR_400 = "{\"status\":400,\"error\":\"Bad Request\",\"message\":\"Invalid ID or JSON body\",\"path\":\"/api/books/abc\"}";
    private static final String ERROR_404 = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Book 999 not found\",\"path\":\"/api/books/999\"}";
    private static final String ERROR_405 = "{\"status\":405,\"error\":\"Method Not Allowed\",\"message\":\"Unsupported HTTP method\",\"path\":\"/api/books/1\"}";
    private static final String ERROR_415 = "{\"status\":415,\"error\":\"Unsupported Media Type\",\"message\":\"Send application/json\",\"path\":\"/api/books\"}";
    private static final String ERROR_500 = "{\"status\":500,\"error\":\"Internal Server Error\",\"message\":\"Unexpected server error\",\"path\":\"/api/books\"}";

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List all books", description = "Return the catalog ordered by ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Return the catalog ordered by ID.", content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = BookResponse.class)),
                examples = @ExampleObject(value = "[" + BOOK + "]"))),
        @ApiResponse(responseCode = "405", description = "Method Not Allowed", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_405))),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_500)))
    })
    public ResponseEntity<List<BookResponse>> list() {
        return ResponseEntity.ok(service.list());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find a book", description = "Read one saved book by ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Read one saved book by ID.", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = BookResponse.class),
                examples = @ExampleObject(value = BOOK))),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_400))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_404))),
        @ApiResponse(responseCode = "405", description = "Method Not Allowed", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_405))),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_500)))
    })
    public ResponseEntity<BookResponse> get(
            @Parameter(description = "Book ID from the catalog", example = "1") @PathVariable long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @PostMapping
    @Operation(summary = "Add a book", description = "Save a book with an automatically assigned ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Save a book with an automatically assigned ID.", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = BookResponse.class),
                examples = @ExampleObject(value = "{\"id\":3,\"title\":\"Emma\",\"author\":\"Jane Austen\",\"isbn\":\"9780141439587\",\"price\":299}"))),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_400))),
        @ApiResponse(responseCode = "415", description = "Unsupported Media Type", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_415))),
        @ApiResponse(responseCode = "405", description = "Method Not Allowed", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_405))),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_500)))
    })
    public ResponseEntity<BookResponse> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    description = "All four fields are required", content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = BookRequest.class), examples = @ExampleObject(value = INPUT)))
            @Valid @RequestBody BookRequest request) {
        BookResponse saved = service.save(null, request);
        return ResponseEntity.created(URI.create("/api/books/" + saved.id())).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a book", description = "Replace all fields and keep the existing ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Replace all fields and keep the existing ID.", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = BookResponse.class),
                examples = @ExampleObject(value = BOOK))),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_400))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_404))),
        @ApiResponse(responseCode = "415", description = "Unsupported Media Type", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_415))),
        @ApiResponse(responseCode = "405", description = "Method Not Allowed", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_405))),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_500)))
    })
    public ResponseEntity<BookResponse> replace(
            @Parameter(description = "Book ID from the catalog", example = "1") @PathVariable long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    description = "All four fields are required", content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = BookRequest.class), examples = @ExampleObject(value = INPUT)))
            @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(service.save(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a book", description = "Remove a book by ID. The response has no body.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Remove a book by ID. The response has no body.", content = @Content),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_400))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_404))),
        @ApiResponse(responseCode = "405", description = "Method Not Allowed", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_405))),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = ERROR_500)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Book ID from the catalog", example = "1") @PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
