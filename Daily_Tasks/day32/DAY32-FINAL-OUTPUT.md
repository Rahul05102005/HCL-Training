# Day 32 | Spring Data JPA Part 1

Verified on 21 December 2026. [Run instructions](README.md) ? [Postman collection](postman/Books-API.postman_collection.json)

## A. Task and implementation

The objective was to persist real books and compare repository query styles. The controller accepts validated requests. BookService manages transactions, maps DTOs and handles missing records. BookRepository combines inherited CRUD, derived queries, JPQL and native SQL. Flyway owns the schema, and Hibernate validates it. The API rejects invalid inputs and duplicate ISBNs.

## B. Day 32 deliverables

The earlier relationship-based catalog moved to day33/catalog for the exercises that depend on it. This folder is now the executable Day 32 Maven project. The inventory omits generated target files.

~~~text
day32/
  DAY32-FINAL-OUTPUT.md
  database/
    sample-queries.sql
  evidence/
    books-restart.json
    maven.txt
    mysql.txt
    postman.json
    sportx-restart.json
  pom.xml
  postman/
    Books-API.postman_collection.json
  README.md
  src/
    main/
      java/
        com/
          hcl/
            day32/
              controller/
                BookController.java
              Day32Application.java
              dto/
                BookRequest.java
                BookResponse.java
              entity/
                Book.java
              exception/
                ApiError.java
                GlobalExceptionHandler.java
                ResourceNotFoundException.java
              repository/
                BookRepository.java
              service/
                BookService.java
      resources/
        application.properties
        db/
          migration/
            V1__create_books_table.sql
            V2__sample_books.sql
    test/
      java/
        com/
          hcl/
            day32/
              controller/
                BookControllerTest.java
              repository/
                BookRepositoryTest.java
              service/
                BookServiceTest.java
      resources/
        application.properties
~~~

## C. MySQL results

The packaged JAR used MySQL **8.0.43** on an isolated loopback server at port 33832. The test databases were hcl_day32 and sportx_review. They are temporary verification databases. Use the README setup for a persistent local database on port 3306. No existing database was modified.

Actual SHOW CREATE TABLE output and initial query results follow. The queries ran before the Postman collection. [Raw MySQL transcript](evidence/mysql.txt) ? [SQL script](database/sample-queries.sql)

~~~sql
CREATE TABLE `books` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(120) NOT NULL,
  `author` varchar(100) NOT NULL,
  `isbn` varchar(13) NOT NULL,
  `price` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_books_isbn` (`isbn`),
  CONSTRAINT `ck_books_price` CHECK ((`price` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
~~~

The following table shows the three rows returned by SELECT before API changes.

~~~text
+----+--------------+--------------+---------------+--------+
| id | title        | author       | isbn          | price  |
+----+--------------+--------------+---------------+--------+
|  1 | Emma         | Jane Austen  | 9780141439587 | 299.00 |
|  2 | Frankenstein | Mary Shelley | 9780141439471 | 349.00 |
|  3 | Persuasion   | Jane Austen  | 9780141439686 | 249.50 |
+----+--------------+--------------+---------------+--------+
~~~

The author substring and native full-name searches both returned Emma and Persuasion. The title fragment stein returned Frankenstein. The ISBN lookup returned Emma. Strict price > 299 returned Frankenstein only. The MySQL transcript includes each result.

Flyway history:

~~~text
+---------+--------------------+---------+
| version | description        | success |
+---------+--------------------+---------+
| 1       | create books table |       1 |
| 2       | sample books       |       1 |
+---------+--------------------+---------+
~~~

## D. Actual HTTP results

[All requests and response bodies](evidence/postman.json). The record created by the collection was removed during the delete test.

| Step | Actual request | HTTP |
|---|---|---|
| Create | POST /api/books | 201 |
| All | GET /api/books | 200 |
| Read | GET /api/books/4 | 200 |
| Author | GET /api/books/search?author=AuSt | 200 |
| Title | GET /api/books/search/title?title=ANGER | 200 |
| ISBN | GET /api/books/isbn/9780141439792 | 200 |
| JPQL | GET /api/books/priced-above?amount=299 | 200 |
| Native | GET /api/books/native?author=Jane%20Austen | 200 |
| Update | PUT /api/books/4 | 200 |
| Delete | DELETE /api/books/4 | 204 |
| Missing | GET /api/books/4 | 404 |

**POST http://127.0.0.1:8032/api/books** ? 201

~~~json
{
  "id": 4,
  "title": "Northanger Abbey",
  "author": "Jane Austen",
  "isbn": "9780141439792",
  "price": 425.5
}
~~~

**GET http://127.0.0.1:8032/api/books/4** ? 200

~~~json
{
  "id": 4,
  "title": "Northanger Abbey",
  "author": "Jane Austen",
  "isbn": "9780141439792",
  "price": 425.5
}
~~~

**GET http://127.0.0.1:8032/api/books/search/title?title=ANGER** ? 200

~~~json
[
  {
    "id": 4,
    "title": "Northanger Abbey",
    "author": "Jane Austen",
    "isbn": "9780141439792",
    "price": 425.5
  }
]
~~~

**PUT http://127.0.0.1:8032/api/books/4** ? 200

~~~json
{
  "id": 4,
  "title": "Northanger Abbey",
  "author": "Jane Austen",
  "isbn": "9780141439792",
  "price": 399
}
~~~

**DELETE http://127.0.0.1:8032/api/books/4** ? 204

Empty response body.

**GET http://127.0.0.1:8032/api/books/4** ? 404

~~~json
{
  "status": 404,
  "error": "Not Found",
  "message": "Book 4 not found",
  "path": "/api/books/4"
}
~~~

### Persistence across restarts

A separate POST created ID 5. After stopping the JVM and starting the same JAR against the same MySQL schema, GET returned exactly the same JSON. The runner asserted equality of every field. [Before and after](evidence/books-restart.json)

~~~text
+----+---------------+------------+---------------+--------+
| id | title         | author     | isbn          | price  |
+----+---------------+------------+---------------+--------+
|  5 | Restart Check | HCL Review | 9780000000002 | 105.00 |
+----+---------------+------------+---------------+--------+
~~~

## E. Tests

| Check | Passed | Failed |
|---|---:|---:|
| Repository integration tests | 4 | 0 |
| Service unit test | 1 | 0 |
| Controller tests | 4 | 0 |
| Postman via Newman, 11 requests | 22 | 0 |
| Existing SportX Maven suite | 53 | 0 |

[Build summaries](evidence/maven.txt). Both Maven packages succeeded. The automated Books integration suite used H2 in MySQL compatibility mode. The Postman requests, SQL checks and restart comparisons used MySQL. The runner also retrieved Swagger UI from port 8032. No requested Day 32 test was skipped. The shared catalog and Days 33, 37 and 38 also passed six Maven regression tests after the module relocation. Evidence is machine-readable output. No screenshots were captured.

## F. SportX persistence review

TournamentController calls TournamentService, which uses TournamentRepository for save, lookup, paging and delete. TournamentEntity maps the tournaments table. The team counts and response lists are query results. No in-memory tournament store required replacement. No new entity, repository, migration, route or authentication change was needed for this assignment.

The existing MySQL and Flyway configuration applied V1 through V5 in the isolated SportX schema. The runner authenticated as a seeded admin, posted a tournament, stopped Java, started a new JVM against the same schema and retrieved /api/v1/tournaments/3. Both ID and name matched. [SportX API responses and SQL](evidence/sportx-restart.json)

~~~text
+----+--------------------------+---------+
| id | name                     | version |
+----+--------------------------+---------+
|  3 | HCL Day 32 1797825305929 |       0 |
+----+--------------------------+---------+
+---------+---------+
| version | success |
+---------+---------+
| 1       |       1 |
| 2       |       1 |
| 3       |       1 |
| 4       |       1 |
| 5       |       1 |
+---------+---------+
~~~

## G. Execution

- Application: day32-books, Java 21, Spring Boot 3.3.4, Maven
- Main class: com.hcl.day32.Day32Application
- JAR: target/day32-run.jar
- MySQL: hcl_day32, configured with BOOKS_URL, BOOKS_USER and BOOKS_PASSWORD
- [Books API](http://127.0.0.1:8032/api/books) ? [Swagger UI](http://127.0.0.1:8032/swagger-ui/index.html)
- Run mvn package followed by java -jar target/day32-run.jar from Daily_Tasks/day32 with the database configured.

## H. Learning outcome

The repository method name expresses a substring search. JPQL uses entity fields for the price comparison. Native SQL uses the real author column. The examples show why an exact author lookup and a substring search can give different results. Flyway history explains which SQL ran, while reading the same ID from a new JVM verifies persistence.

Day 32 implementation and supporting evidence are complete.
