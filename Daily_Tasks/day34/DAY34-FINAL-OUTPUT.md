# Day 34 | AI Integration with Spring Boot

## A. Task information

Review AI-assisted code against REST and validation requirements, correct concrete defects and verify the resulting API. Codex simulated the Copilot workflow. See the [prompt](AI-PROMPT.md) and [review notes](AI-USAGE.md).

## B. Implementation summary

Java 21, Spring Boot 3.3.4, Maven, Spring MVC, Jakarta Validation, Spring Data JPA, Flyway and MySQL 8 power the Product API. H2 runs the integration tests. The eight routes cover collection and item reads, creation, replacement, partial edits, deletion, search and pagination. Section F shows every route exercised.

## C. Files created or updated

- `src/main/resources/application.properties`
- `src/test/resources/application.properties`
- `src/main/resources/db/migration/V1__products.sql`
- `src/main/resources/db/migration/V2__samples.sql`
- `src/main/java/com/hcl/day34/Day34Application.java`
- `src/test/java/com/hcl/day34/ProductApiTest.java`
- `src/test/java/com/hcl/day34/ProductErrorTest.java`
- `src/test/java/com/hcl/day34/ProductServiceTest.java`
- `src/main/java/com/hcl/day34/controller/ProductController.java`
- `src/main/java/com/hcl/day34/dto/ProductRequest.java`
- `src/main/java/com/hcl/day34/dto/ProductResponse.java`
- `src/main/java/com/hcl/day34/entity/Product.java`
- `src/main/java/com/hcl/day34/exception/GlobalExceptionHandler.java`
- `src/main/java/com/hcl/day34/exception/ResourceNotFoundException.java`
- `src/main/java/com/hcl/day34/repository/ProductRepository.java`
- `src/main/java/com/hcl/day34/service/ProductService.java`


The module also includes `pom.xml`, `README.md`, `AI-PROMPT.md`, `AI-USAGE.md`, `DAY34-FINAL-OUTPUT.md`, `review/ProductController.java.txt`, `postman/Products-API.postman_collection.json` and `evidence/mysql-run.json`.

## D. AI code review results

| No. | Identified issue | Original problem | Correction made | File |
|---|---|---|---|---|
| 1 | Entity exposure | Clients could send persistence fields and receive the entire entity | Bind ProductRequest and return ProductResponse | ProductController.java, ProductResponse.java |
| 2 | Wrong success codes | Create and delete defaulted to 200 | Send 201 with Location and 204 with no body | ProductController.java |
| 3 | Missing validation | Negative stock reached save | Apply @Valid and @PositiveOrZero with @NotNull | ProductController.java, ProductRequest.java |
| 4 | Field injection | The controller relied on a hidden mutable repository field | Generate a constructor for the final service dependency | ProductController.java |
| 5 | Unbounded reads | findAll loaded every row | Use Pageable with a 100-row limit and deterministic ID order | ProductService.java |
| 6 | Verb route | The URL repeated the action | POST to the collection | ProductController.java |
| 7 | Missing error mapping | Optional.get threw on absent IDs | Translate ResourceNotFoundException to 404 | ProductService.java, GlobalExceptionHandler.java |
| 8 | Split database operation | Controller called find and delete separately | Run both in one service transaction | ProductService.java |

## E. Before and after

Compare the [initial controller](review/ProductController.java.txt) with the [final controller](src/main/java/com/hcl/day34/controller/ProductController.java) and [service](src/main/java/com/hcl/day34/service/ProductService.java). The snippets omit unrelated lines.

| Concern | Before | After |
|---|---|---|
| Boundary | `public Product create(@RequestBody Product product)` | `public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest input)` |
| Status | `return products.save(product);` | `ResponseEntity.created(URI.create("/api/products/" + result.id())).body(result)` |
| Stock | `@RequestBody Product product` | `@NotNull @PositiveOrZero Integer quantity` in the validated DTO |
| Dependencies | `@Autowired ProductRepository products;` | `@RequiredArgsConstructor` with `private final ProductService service;` |
| Paging | `products.findAll()` | `products.findAll(request).map(ProductResponse::from)` |
| Route | `@PostMapping("/createProduct")` | `@PostMapping` under `/api/products` |
| Missing ID | `products.findById(id).get()` | `products.findById(id).orElseThrow(() -> new ResourceNotFoundException(id))` |
| Delete | `products.delete(products.findById(id).get());` in controller | `@Transactional` service method calls `products.delete(require(id));` |

## F. API execution results

Newman ran the [collection](postman/Products-API.postman_collection.json) against the packaged application at http://127.0.0.1:8034. The [recorded exchanges](evidence/mysql-run.json) include the request bodies and parsed JSON responses. The product ID below came from this run.

| Method | Request path | HTTP status |
|---|---|---|
| POST | `/api/products` | 201 |
| GET | `/api/products` | 200 |
| GET | `/api/products/3` | 200 |
| POST | `/api/products` | 409 |
| PUT | `/api/products/3` | 200 |
| PATCH | `/api/products/3` | 200 |
| GET | `/api/products/search?q=training` | 200 |
| GET | `/api/products/page?page=0&size=1` | 200 |
| POST | `/api/products` | 400 |
| PATCH | `/api/products/3` | 400 |
| DELETE | `/api/products/3` | 204 |
| GET | `/api/products/3` | 404 |

```http
POST /api/products
{
  "name": "Training Net 5b811eee-3ad1-4363-9f9c-ab832dda2778",
  "description": "Mesh",
  "category": "Sports",
  "price": 125.5,
  "quantity": 4
}

HTTP 201
{
  "id": 3,
  "name": "Training Net 5b811eee-3ad1-4363-9f9c-ab832dda2778",
  "description": "Mesh",
  "category": "Sports",
  "price": 125.5,
  "quantity": 4,
  "createdAt": "2026-12-21T14:19:05.6003144",
  "updatedAt": "2026-12-21T14:19:05.6003144"
}
```

```http
PATCH /api/products/3
{
  "quantity": 0
}

HTTP 200
{
  "id": 3,
  "name": "Training Net 5b811eee-3ad1-4363-9f9c-ab832dda2778",
  "description": "Nylon",
  "category": "Sports",
  "price": 125.5,
  "quantity": 0,
  "createdAt": "2026-12-21T14:19:05.600314",
  "updatedAt": "2026-12-21T14:19:06.2374263"
}
```

```http
POST /api/products
{
  "name": " ",
  "description": "Mesh",
  "category": "Sports",
  "price": 125.5,
  "quantity": -1
}

HTTP 400
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Check the product fields",
  "instance": "/api/products",
  "errors": [
    "quantity must be greater than or equal to 0",
    "name must not be blank"
  ]
}
```

```http
GET /api/products/3

HTTP 404
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Product 3 was not found",
  "instance": "/api/products/3"
}
```

## G. Test results

| Verification | Passed | Failed | Skipped |
|---|---:|---:|---:|
| ProductApiTest on H2 | 6 | 0 | 0 |
| ProductServiceTest on H2 | 2 | 0 | 0 |
| ProductErrorTest with mocked failure | 1 | 0 | 0 |
| SportX Maven suite in the working tree | 57 | 0 | 0 |
| Newman assertions on MySQL | 24 | 0 | 0 |

Maven packaged `target/day34-run.jar` successfully. All 12 HTTP requests completed. The separate MVC test simulated a service error and checked HTTP 500 with a safe message. A temporary local MySQL 8.0.43 instance on port 33834 applied Flyway V1 and V2 successfully. A SQL count after deletion returned two seed rows. The instance was shut down and removed. Follow the [README](README.md) to use a persistent local schema.

## H. Sports Tournament integration

Team Management already used JPA, DTOs, @Valid, constructor injection and transactional writes. I kept the existing routes, roles, ownership checks and schema. The review focused on registration, player creation and paging.

| Observed problem | Change in SportX backend |
|---|---|
| Two registrations could count the same free tournament slot | TournamentRepository.lockById takes a pessimistic write lock before TeamService counts teams. |
| Two player additions could both see one roster vacancy | TeamRepository.lockById serializes roster additions for that team before counting. |
| A blank short name bypassed the null-only fallback | TeamService checks isBlank and derives a code from the stripped team name. |
| substring(0, 3) could split a Unicode character and uppercase depended on machine locale | Use offsetByCodePoints and Locale.ROOT. |
| Padded team, college and player names were stored as submitted | Strip outer whitespace before saving. |
| Equal names or jersey numbers could change order between pages | PaginationSupport adds an ID tie-breaker when ID sorting is allowed. |
| A valid int page and size could multiply beyond JPA's offset range | Multiply as long and reject offsets above Integer.MAX_VALUE with a bad request. |

TeamReviewTest checks both locking queries, the offset guard and stable sorting. It does not simulate simultaneous production traffic. The shared paging helper also applies to other lists that allow ID sorting.

## I. Learning outcome

I learned to test generated code against observable behavior. A successful save alone does not establish that POST sends a Location header, a rejected PATCH leaves stock unchanged, or DELETE returns an empty response. I also learned why a transaction alone may not protect a capacity check when two writers count the same available slot.
