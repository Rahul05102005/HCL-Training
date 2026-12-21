# Day 32 | Spring Data JPA Part 1

This Java 21 exercise follows a request from BookController through BookService and BookRepository to MySQL. See [the measured results](DAY32-FINAL-OUTPUT.md) for the run evidence.

## Set up MySQL 8

Use a new database. The previous multi-day library exercise used different tables and migration checksums. Its code now lives under day33/catalog. Do not apply these migrations to that schema or to SportX.

In MySQL Workbench, connect with a database administrator and run the following. Replace the example password marker with a new local password. If you already have an account with schema privileges, skip the user creation and grant steps.

~~~sql
CREATE DATABASE IF NOT EXISTS hcl_day32 CHARACTER SET utf8mb4;
CREATE USER 'books32'@'localhost' IDENTIFIED BY '<choose a local password>';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON hcl_day32.* TO 'books32'@'localhost';
~~~

## Run from HCL-Training in PowerShell

~~~powershell
Set-Location Daily_Tasks/day32
$env:BOOKS_URL = 'jdbc:mysql://localhost:3306/hcl_day32'
$env:BOOKS_USER = 'books32'
$env:BOOKS_PASSWORD = (Get-Credential -UserName $env:BOOKS_USER -Message 'Enter your MySQL password').GetNetworkCredential().Password
mvn package
java -jar target/day32-run.jar
~~~

The URL above is the default. Adjust the port for your MySQL service. The username and password are mandatory for normal startup. On this PC you can use **mvn -s ../../Sports_tournament/backend/.m2/settings-sportx.xml package** to reuse the existing cache. You can also run **mvn spring-boot:run**. Open [Swagger UI](http://127.0.0.1:8032/swagger-ui/index.html) or [the catalog](http://127.0.0.1:8032/api/books).

Run **mvn test** for the isolated tests. They use H2 in MySQL compatibility mode with the same migrations. A real MySQL run is essential to verify dialect behavior. To try persistence yourself, create a book, record its ID, stop Java with Ctrl+C and repeat the java command. Retrieve that ID before deleting the book.

## Test the routes

Import [Books-API.postman_collection.json](postman/Books-API.postman_collection.json) and run the collection in order. Its base variable defaults to http://127.0.0.1:8032. Creation captures the new ID and deletion uses only that ID. Use an unused ISBN if an earlier run stopped before cleanup.

| Method and path | Expected result |
|---|---|
| GET /api/books | 200, array ordered by ID |
| GET /api/books/1 | 200, one book |
| POST /api/books | 201, generated ID and Location |
| PUT /api/books/4 | 200, replacement with the same ID |
| DELETE /api/books/4 | 204, empty body |
| GET /api/books/search?author=AuSt | 200, case-insensitive author substring |
| GET /api/books/search/title?title=stein | 200, matching titles |
| GET /api/books/isbn/9780141439587 | 200, exact ISBN |
| GET /api/books/priced-above?amount=299 | 200, strictly higher prices |
| GET /api/books/native?author=Jane%20Austen | 200, exact author ignoring case |

For POST or PUT send application/json. Substitute a real ID in the paths above.

~~~json
{"title":"Northanger Abbey","author":"Jane Austen","isbn":"9780141439792","price":425.50}
~~~

Example response on a fresh database:

~~~json
{"id":4,"title":"Northanger Abbey","author":"Jane Austen","isbn":"9780141439792","price":425.50}
~~~

Invalid fields return 400. Missing IDs or ISBNs return 404. Duplicate ISBNs return 409. Empty search lists return 200. Prices use BigDecimal and DECIMAL(10,2). ISBN is text so leading zeroes are retained. Validation checks format, not the ISBN checksum.

## What the code does

- JPA defines Java persistence rules. Hibernate implements them and translates entity operations into SQL. Spring Data JPA builds repository implementations on top of JPA.
- An entity represents a persistent row. @Entity registers Book, @Table selects books, @Id identifies the primary key and @GeneratedValue with IDENTITY lets MySQL assign the auto-increment ID. @Column describes constraints such as length, nullability, uniqueness, precision and scale.
- A repository is the application's database access interface. JpaRepository<Book, Long> supplies save, findAll, findById and delete. Spring creates the implementation at startup. The service handles transactions and maps entities to response DTOs.
- A derived query uses the method name. findByAuthorContainingIgnoreCase becomes a case-insensitive LIKE comparison with wildcards around the supplied text. The title lookup works the same way. findByIsbn returns an Optional because ISBN is unique.
- JPQL uses Java types and properties. In BookRepository the @Query expression selects Book where b.price > :amount. Hibernate translates it for the database.
- Native SQL uses the physical books table. @Query with nativeQuery=true binds the author to a parameter. LOWER on both sides makes the full-name comparison case-insensitive. Run [sample-queries.sql](database/sample-queries.sql) after selecting hcl_day32 to compare results.

## Schema management

Flyway applies V1 to create books and V2 to insert three examples. It records versions, checksums and success in flyway_schema_history. On later starts it validates the history and skips applied migrations. Add a new version for a schema change. Keeping the same ordered scripts in every environment makes changes reproducible.

| Hibernate ddl-auto | Behavior |
|---|---|
| none | Leave schema management to another tool |
| validate | Check mappings on startup without modifying tables |
| update | Attempt automatic changes without a reviewed version history |
| create | Recreate the schema on startup, losing existing rows |
| create-drop | Recreate on startup and drop on shutdown |

The application uses **validate** after Flyway. No Hibernate schema generation is needed.
