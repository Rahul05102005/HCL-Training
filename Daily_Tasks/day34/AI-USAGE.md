# Day 34 AI review

## 1. AI coding prompt

Codex used this brief to simulate a Copilot workflow. GitHub Copilot was not invoked.

Generate a Java 21 Spring Boot 3 Maven Product API under com.hcl.day34. Model id, name, description, category, decimal price, quantity and creation/update timestamps. Use a JPA entity, JpaRepository with derived search and Pageable, transactional service, request and response DTOs, and REST controller. Support CRUD including PUT and PATCH at /api/products, plus /search and /page. Validate required fields and numeric limits, handle missing IDs and duplicate names with JSON errors, integrate MySQL using Flyway and test with H2. Include tests for HTTP behavior and business rules.

## 2. Generated implementation

The first pass was a deliberately incomplete controller for review. It is stored as text outside the build. The executable version uses the Day 33 Maven and database conventions.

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

Supporting files include `pom.xml`, `AI-PROMPT.md`, `review/ProductController.java.txt`, `postman/Products-API.postman_collection.json`, `evidence/mysql-run.json`, `README.md` and `DAY34-FINAL-OUTPUT.md`.

## 3. Code review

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

## 4. Before and after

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

### SportX review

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

## 5. Learning outcome

A generated controller can compile while letting callers supply an ID or returning 200 for a missing operation. I checked the request boundary, transaction scope and error responses independently. For PATCH, validating the merged DTO catches an explicit null while preserving fields the caller omitted. The tests make those decisions repeatable.
