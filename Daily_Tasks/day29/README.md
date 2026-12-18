# Day 29 – RESTful API Development Part 2

The goal is to build on Day 28 by using different response formats, updating only selected fields, and navigating an author’s collection of books. Both projects continue to use the v1 API prefix.

## Content negotiation

Content negotiation lets a client choose a supported representation of a resource. The `Accept` request header describes the preferred response format. `Content-Type` describes the format of the body being sent. For example, a client can send JSON and ask for an XML response.

Spring matches the controller's `produces` values against Accept and its `consumes` values against the incoming Content-Type. Jackson message converters serialize and deserialize Java objects. The XML dependency is managed by Spring Boot 3.3.4, which also manages Jackson JSON. An unsupported Accept produces 406. An unsupported request body type produces 415.

| Format | Example Accept value | Typical use |
| --- | --- | --- |
| JSON | application/json | Compact structured data for web clients |
| XML | application/xml | Element-based data for clients using XML |

## PUT and PATCH

PUT requires all five writable book fields. PATCH accepts only the fields to change. The service validates the merged result first, then applies only non-null supplied values to the current book instance. Failed validation leaves the stored resource unchanged.

The existing `BookUpdateRequest` record uses nullable fields. With this simple representation, an omitted field and an explicit JSON null both bind to null. Both mean keep the old value. Clearing a value would need a different representation that tracks field presence. Prices must be nonnegative and years must be valid.

## Nested resources

One author can have many books. Each book stores an author reference and its response contains the existing author name plus authorId. The original top-level book endpoints accept the author name and resolve or create the matching author by normalized case-insensitive name. The nested POST takes the author ID from the path. A supplied author name must agree with it. Author names are unique for this simple lab.

The nested list filters by author ID. An existing author with no books returns an empty array; a missing author returns 404. Deleting a book leaves its author available.

## API versioning

Versioning keeps incompatible API contracts identifiable.

| Approach | Example | Advantage | Disadvantage |
| --- | --- | --- | --- |
| URI | /api/v1/books | Visible and easy to route | Changing versions changes URLs |
| Request parameter | /api/books?version=1 | Easy for clients to add | Version can be overlooked or omitted |
| Header | X-API-Version: 1 | Stable resource URLs | Harder to discover in a browser |
| Media type | Accept: application/vnd.books.v1+json | Can express format and contract together | More complex negotiation |

This lab uses URI versioning so every route shows its contract version.

## Spring annotations

`@RestController` writes response bodies. `@RequestMapping` defines the common route and media types. `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, and `@DeleteMapping` identify each method. `@PathVariable` reads book and author IDs. `@RequestParam` reads search filters. `@RequestBody` binds the request to a DTO. `@Service` marks the class that validates and stores data. Constructor injection supplies the service to both controllers.

## Books API endpoints

All paths below start with /api/v1 and support JSON and XML. The lab runs on port 8083 so Day 28 can keep port 8082.

| Method | Path | Success |
| --- | --- | --- |
| GET | /books | 200 |
| GET | /books/{id} | 200 |
| GET | /books/search?title=java | 200 |
| POST | /books | 201 with Location |
| PUT | /books/{id} | 200 |
| PATCH | /books/{id} | 200 |
| DELETE | /books/{id} | 204, empty body |
| GET | /authors | 200 |
| GET | /authors/{authorId} | 200 |
| POST | /authors | 201 with Location |
| GET | /authors/{authorId}/books | 200 |
| POST | /authors/{authorId}/books | 201 with book Location |

## SportX tournament endpoints

The existing Spring Boot backend already provides these routes, validation and authorization. The Day 28 request and response records remain in use. Day 29 verifies partial updates with the real service and adds a parent existence check in the existing team query.

| Method | Path under /api/v1 | Success |
| --- | --- | --- |
| GET | /tournaments | 200 |
| GET | /tournaments/{id} | 200 |
| POST | /tournaments | 201 with Location |
| PUT | /tournaments/{id} | 200 |
| PATCH | /tournaments/{id} | 200 |
| DELETE | /tournaments/{id} | 204 |
| GET | /tournaments/{id}/teams | 200 |

Public reads use the existing response envelope and pagination. Writes require the existing roles and tournament ownership checks. The actual tournament API is configured for JSON and problem JSON. XML is an exercise in the independent Books app. SportX still uses its database-backed repositories.

## Sample requests and responses

POST /api/v1/books with Content-Type application/json.

```json
{"title":"Effective Java","author":"Joshua Bloch","category":"Programming","price":650,"publishedYear":2018}
```

PATCH /api/v1/books/1 with Content-Type application/json.

```json
{"price":700}
```

Example response after the first book is created and patched.

```json
{"id":1,"title":"Effective Java","author":"Joshua Bloch","authorId":1,"category":"Programming","price":700,"publishedYear":2018}
```

GET /api/v1/books/1 with Accept application/xml returns a representation such as:

```xml
<BookResponse>
    <id>1</id>
    <title>Effective Java</title>
    <author>Joshua Bloch</author>
    <authorId>1</authorId>
    <category>Programming</category>
    <price>700</price>
    <publishedYear>2018</publishedYear>
</BookResponse>
```

POST /api/v1/authors creates a named author and returns 201 with the new author ID. Use that ID in POST /api/v1/authors/{authorId}/books. The nested body contains title, category, price and publishedYear. The Location response points to the canonical /api/v1/books/{id}.

## Run and test with Postman

From the repository root:

```powershell
mvn -f Daily_Tasks/day29/books-api/pom.xml spring-boot:run
```

1. Import [Books API Day 29](postman/Books_API_Day29.postman_collection.json). The collection extends the Day 28 requests and uses http://localhost:8083. Run it in order to capture the IDs from creation. The list starts empty each time the app starts.
2. To compare formats, send Get books as JSON and Get books as XML after Create book. The response Content-Type and body change.
3. Run the PATCH and author requests. The collection creates its own practice author and stores the ID.
4. Import [Sports Tournament API Day 29](postman/Sports_Tournament_API_Day29.postman_collection.json). Start SportX using the existing database and backend configuration. Set baseUrl and token to the URL and an Admin or Organiser access token. Verify sportId against the catalog before running the collection on a practice database. The routes create and delete a practice tournament.

## Common errors

| Status | Meaning in this exercise |
| --- | --- |
| 400 | Missing fields, invalid price, malformed request or conflicting author name |
| 401 / 403 | SportX authentication or permission failure |
| 404 | Book, author or tournament ID does not exist |
| 406 | Requested response representation is unsupported |
| 409 | Duplicate author or SportX resource conflict |
| 415 | Unsupported incoming request body format |

I learnt how to negotiate representations, preserve data during partial writes, express a parent-child relationship in the URL, and retain the API's existing contract while extending it.

## Validation results

The Java 21 Maven build succeeded. I started the packaged Books API and ran all 23 request definitions from the collection over HTTP. The JSON and XML list requests, 406 and 415 errors, full replacement, price and title patches, author creation, nested book creation, author filtering, 404 and 400 responses, and empty 204 responses passed. I also checked XML request deserialization, the two creation Location headers, validation before mutation, and moving a book to a different author.

The SportX Maven test suite passed all 42 tests using its H2 test profile. The suite covers tournament CRUD, DTO mapping, authentication, permissions, partial updates and nested team listing, including a missing parent. Both Postman files were parsed successfully. The actual Postman desktop application and SportX's live MySQL runtime were outside the verification run.
