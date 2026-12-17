# Day 28 – RESTful API Development Part 1

I built a Books API to practise CRUD, then applied the same HTTP response and DTO patterns to SportX's tournament controller.

## How a request reaches the service

A REST API gives each resource a URL. Clients use HTTP methods to read, create, replace, edit, or remove it. In Spring, `@RestController` sends the method's result as the response body. `@RequestMapping` sets the common URL prefix. `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, and `@DeleteMapping` select the method and route.

- `@PathVariable` reads the ID in `/api/v1/books/1`. `@RequestParam` reads the title in `/api/v1/books/search?title=java`.
- `@RequestBody` converts incoming JSON into a request DTO.
- `ResponseEntity` sets the response status, headers, and body. A created book returns 201 and a `Location` header pointing to its own URL. A successful delete returns 204 with an empty body.
- A DTO is the shape sent across the API. A model holds the application's data internally. Separate DTOs let you choose which fields callers can write or read, even when the internal model changes. A Java record supplies a constructor and accessors for its fixed components. A regular class lets you define mutable fields and custom access patterns.

## Books API

The application uses Java 21, Spring Boot 3.3.4, and Spring Web. The service keeps books in a synchronized map and assigns IDs in order. The map starts empty and resets when the app restarts.

| Method | Path | Successful response |
| --- | --- | --- |
| GET | `/api/v1/books` | 200 and a list |
| GET | `/api/v1/books/{id}` | 200 and one book |
| POST | `/api/v1/books` | 201, a book, and its URL in Location |
| PUT | `/api/v1/books/{id}` | 200 and the replacement |
| PATCH | `/api/v1/books/{id}` | 200 and the book after applying supplied values |
| DELETE | `/api/v1/books/{id}` | 204 and an empty body |
| GET | `/api/v1/books/search?title=java` | 200 and case-insensitive title matches |

POST and PUT require all five writable fields. In PATCH, omitted or null fields retain their previous values. Blank text, negative prices, invalid publication years, and malformed JSON return 400. Unknown IDs return 404.

Send this body to POST or PUT.

```json
{"title":"Effective Java","author":"Joshua Bloch","category":"Programming","price":650.00,"publishedYear":2018}
```

The first creation returns 201, `Location: /api/v1/books/1`, and a body like this.

```json
{"id":1,"title":"Effective Java","author":"Joshua Bloch","category":"Programming","price":650.00,"publishedYear":2018}
```

## Run and try both collections

From the repository root, start the Books API on port 8082.

```powershell
mvn -f Daily_Tasks/day28/books-api/pom.xml spring-boot:run
```

1. Import the [Books collection](books-api/postman/Books_API.postman_collection.json). Run it in order. Create saves the returned `bookId` for the subsequent read, updates, delete, and 404 check.
2. Start SportX using its normal backend and database setup. Import the [SportX collection](postman/Sports_Tournament_API.postman_collection.json). Set `baseUrl`, set `token` to an Admin or Organiser access token, and use a valid catalog `sportId` in the create and replacement bodies. Run it against a practice database.
3. The SportX collection generates future dates and saves the created `tournamentId`. Its delete removes that practice tournament. Public reads need no token.

## SportX tournament endpoints

SportX already implements GET collection, GET by ID, POST, PUT, and DELETE under `/api/v1/tournaments`. Day 28 converts its existing create/replace request and response DTOs to records and adds the created tournament's URL as the POST Location header. Existing bean validation, JSON response envelopes, role and ownership checks, and database-backed services remain in use. The partial update keeps its existing DTO and validation rules.

A successful tournament create returns 201 with a response envelope containing the created record in `data`, for example `{"success":true,"message":"Tournament created successfully","data":{"id":42,"name":"Day 28 Practice Cup"}}` with other tournament fields. Its Location points to `/api/v1/tournaments/42`.

## Common errors

| Symptom | What to check |
| --- | --- |
| 400 | Check JSON, content type, and required values. Tournament start and end dates must meet the backend validation rules. |
| 401 or 403 | Check the SportX token, role, and tournament ownership. |
| 404 | Confirm the URL and the ID saved by the create request. |
| Address already in use | Start on another port and update the collection's baseUrl. |
| SportX cannot connect | Start the configured database and check the backend's connection settings. |

The exercise shows how to keep a controller thin, put validation and writes in a service, and verify HTTP behavior as well as the returned JSON.

## Verification

The Books Maven build passed. I ran all nine collection requests against the packaged application and checked the 201 Location, the PUT and PATCH values, the search result, the empty 204 body, and the 404 and 400 errors. Both collections were checked as JSON. The HTTP run used the collection request definitions outside the Postman desktop app.

The SportX backend suite passed all 41 tests with the H2 test profile. This exercised the real controller, service, and repository wiring through Spring's test harness. The SportX Postman collection against a live MySQL-backed server was outside this verification run.
