# Day 33 | Spring Data JPA Part 2

[Run guide](README.md) | [Postman requests](postman/Books-API.postman_collection.json) | [SQL script](database/sample-queries.sql)

## A. Task summary

Model linked records, compare lazy loading with a fetch join, page a sorted catalog and protect inventory against partial and competing writes. The standalone application uses MySQL, an independent Flyway history, Hibernate schema validation and DTO responses. Day 32 retains its original schema.

## B. Source inventory

Generated build artifacts are excluded.

~~~text
day33/
  DAY33-FINAL-OUTPUT.md
  database/
    sample-queries.sql
  evidence/
    hibernate.txt
    mysql.txt
    postman.json
    tests.txt
  pom.xml
  postman/
    Books-API.postman_collection.json
  README.md
  src/
    main/
      java/
        com/
          hcl/
            books/

            day33/
              controller/
                AuthorController.java
                BookController.java
              Day33Application.java
              dto/
                AuthorRequest.java
                AuthorResponse.java
                BookPage.java
                BookRequest.java
                BookResponse.java
                BorrowResponse.java
              entity/
                Author.java
                Book.java
                BorrowRecord.java
                Course.java
                Student.java
              exception/
                ApiError.java
                BorrowException.java
                GlobalExceptionHandler.java
                ResourceNotFoundException.java
              repository/
                AuthorRepository.java
                BookRepository.java
                BorrowRepository.java
                CourseRepository.java
                StudentRepository.java
              service/
                AuthorService.java
                BookService.java
                BorrowAudit.java
                BorrowService.java
      resources/
        application.properties
        db/
          migration/
            V1__authors_and_books.sql
            V2__borrowing_and_version.sql
            V3__enrollments.sql
            V4__sample_data.sql
    test/
      java/
        com/
          hcl/
            books/

            day33/
              BookTest.java
              LibraryTest.java
      resources/
        application.properties
~~~

## C. Relationships

The author response below shows both books before borrowing and deletion. Each child holds author_id. The API returns authorId and authorName without recursively embedding the author. Student owns student_courses and Course references the inverse collection. The enrollment test flushes and reloads a link. [MySQL joins and migration history](evidence/mysql.txt) show the API database after the run.

**GET http://127.0.0.1:8033/api/authors/4** -> 200

~~~json
{
  "id": 4,
  "name": "Review Author",
  "email": "review84b34c50-cbe4-4894-b381-68cb577c4a90@example.org",
  "books": [
    {
      "id": 8,
      "title": "Review A",
      "isbn": "1797832356303",
      "price": 149,
      "availableCopies": 1,
      "authorId": 4,
      "authorName": "Review Author",
      "version": 0
    },
    {
      "id": 9,
      "title": "Review B",
      "isbn": "2797832356303",
      "price": 149,
      "availableCopies": 2,
      "authorId": 4,
      "authorName": "Review Author",
      "version": 0
    }
  ]
}
~~~

## D. Pagination

This page was read after the collection created its two titles. The initial seven seeded titles alone also fill two pages at size five.

**GET http://127.0.0.1:8033/api/books/page?page=0&size=5&sortBy=title&direction=asc** -> 200

~~~json
{
  "content": [
    {
      "id": 6,
      "title": "Bleak House",
      "isbn": "9780141439723",
      "price": 420,
      "availableCopies": 2,
      "authorId": 3,
      "authorName": "Charles Dickens",
      "version": 0
    },
    {
      "id": 1,
      "title": "Emma",
      "isbn": "9780141439587",
      "price": 299,
      "availableCopies": 3,
      "authorId": 1,
      "authorName": "Jane Austen",
      "version": 0
    },
    {
      "id": 3,
      "title": "Frankenstein",
      "isbn": "9780141439471",
      "price": 349,
      "availableCopies": 0,
      "authorId": 2,
      "authorName": "Mary Shelley",
      "version": 0
    },
    {
      "id": 5,
      "title": "Great Expectations",
      "isbn": "9780141439563",
      "price": 375,
      "availableCopies": 4,
      "authorId": 3,
      "authorName": "Charles Dickens",
      "version": 0
    },
    {
      "id": 7,
      "title": "Little Dorrit",
      "isbn": "9780141439969",
      "price": 275,
      "availableCopies": 1,
      "authorId": 3,
      "authorName": "Charles Dickens",
      "version": 0
    }
  ],
  "currentPage": 0,
  "pageSize": 5,
  "totalElements": 9,
  "totalPages": 2,
  "first": true,
  "last": false
}
~~~

## E. Lazy reads and fetch join

The repository test measured prepared statements in separate transactions against the seed data. Both mappings produced the same author DTOs. The first SQL pattern repeatedly selects books by author_id. The second uses a single outer join. [Captured SQL](evidence/hibernate.txt)

~~~text
BEGIN LAZY
select a1_0.id,a1_0.email,a1_0.name from authors a1_0
select b1_0.author_id,b1_0.id,b1_0.available_copies,b1_0.isbn,b1_0.price,b1_0.title,b1_0.version from books b1_0 where b1_0.author_id=? order by b1_0.id
select b1_0.author_id,b1_0.id,b1_0.available_copies,b1_0.isbn,b1_0.price,b1_0.title,b1_0.version from books b1_0 where b1_0.author_id=? order by b1_0.id
select b1_0.author_id,b1_0.id,b1_0.available_copies,b1_0.isbn,b1_0.price,b1_0.title,b1_0.version from books b1_0 where b1_0.author_id=? order by b1_0.id
BEGIN FETCH JOIN
select distinct a1_0.id,b1_0.author_id,b1_0.id,b1_0.available_copies,b1_0.isbn,b1_0.price,b1_0.title,b1_0.version,a1_0.email,a1_0.name from authors a1_0 left join books b1_0 on a1_0.id=b1_0.author_id order by a1_0.id,b1_0.id
QUERY COUNTS authors=3 lazy=4 join=1
~~~

## F. Rollback and propagation

The service sent an inventory UPDATE before throwing BorrowException. The stock, version and borrow rows remained unchanged after rollback. The REQUIRES_NEW attempt survived. These are SQL snapshots taken on an independent connection at the two GET requests.

~~~text
Before rollback
+----+------------------+---------+-------+----------+
| id | available_copies | version | loans | attempts |
+----+------------------+---------+-------+----------+
|  9 |                2 |       0 |     0 |        0 |
+----+------------------+---------+-------+----------+
After rollback
+----+------------------+---------+-------+----------+
| id | available_copies | version | loans | attempts |
+----+------------------+---------+-------+----------+
|  9 |                2 |       0 |     0 |        1 |
+----+------------------+---------+-------+----------+
~~~

**POST http://127.0.0.1:8033/api/books/9/borrow?failAfterFlush=true** -> 409

~~~json
{
  "status": 409,
  "error": "Conflict",
  "message": "Demo failure after inventory flush",
  "path": "/api/books/9/borrow"
}
~~~

Independent repository test: ROLLBACK copies=3 -> 3 version=0 -> 0 loans=0 attempts=0 -> 1.

The separate one-copy book produced this committed loan. A second attempt returned 409 with message "No copies available".

**POST http://127.0.0.1:8033/api/books/8/borrow** -> 201

~~~json
{
  "recordId": 1,
  "bookId": 8,
  "borrower": "Ravi",
  "availableCopies": 0,
  "version": 1
}
~~~

## G. Optimistic locking

Two threads started separate transactions and met at a barrier after reading the same database version. The second flushed after the first committed. Hibernate rejected its stale UPDATE. The test required an optimistic-locking exception and exactly one stock reduction.

~~~text
CONCURRENT book=5 bothRead=0 winnerVersion=1 copies=4 -> 3 loser=ObjectOptimisticLockingFailureException
~~~

The HTTP demonstration separately submitted the old version after a successful edit. A final GET confirmed the price stayed at 175.

**PUT http://127.0.0.1:8033/api/books/9** -> 200

~~~json
{
  "id": 9,
  "title": "Review B",
  "isbn": "2797832356303",
  "price": 175,
  "availableCopies": 2,
  "authorId": 4,
  "authorName": "Review Author",
  "version": 1
}
~~~

**PUT http://127.0.0.1:8033/api/books/9** -> 409

~~~json
{
  "status": 409,
  "error": "Conflict",
  "message": "Book changed. Reload the latest version and retry.",
  "path": "/api/books/9"
}
~~~

## H. SportX integration

TeamEntity now exposes a lazy inverse roster mapped by PlayerEntity.team. No DDL or cascading delete is necessary. The added test compares the roster with the player repository count and checks the owning IDs. Tournament.teams maps Team.tournament. Match reaches the tournament and assigned referee via its fixture. The existing fixture foreign keys remain authoritative.

Existing tournament, team, match and player listings already use paging, allowed sort fields and response headers. Repository entity graphs load required to-one data and grouped queries count teams or players. TournamentControllerTest checks the tournament listing query ceiling. MatchService uses transactional writes for scoring and finalization. TournamentEntity and MatchEntity already use @Version with V4. The Day 33 change preserves SportX authentication, MySQL storage and routes.

## I. Verification

- Day 33 Maven package and tests on MySQL: [INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
- Default H2 run of the same nine tests: 9 passed, 0 failed, 0 skipped.
- SportX regression suite with the existing test profile: [INFO] Tests run: 54, Failures: 0, Errors: 0, Skipped: 0
- Packaged Day 33 application: Swagger UI served on port 8033. Newman ran 19 requests and 38 assertions with 0 failures.
- [Test log summary](evidence/tests.txt) | [HTTP output](evidence/postman.json) | [SQL evidence](evidence/mysql.txt)

The temporary MySQL 8.0.43 instance used port 33833 with hcl_day33_test for automated tests and hcl_day33 for the API. Use the README setup to create a persistent local database. No existing data was used for the test runs.

## J. Execution

Main class: com.hcl.day33.Day33Application. From Daily_Tasks/day33 configure DAY33_URL, DAY33_USER and DAY33_PASSWORD as described in the README. Run mvn package followed by java -jar target/day33-run.jar. The default Maven test configuration uses H2. Open [Swagger](http://127.0.0.1:8033/swagger-ui/index.html) and import [the collection](postman/Books-API.postman_collection.json).

| Request | Captured result |
|---|---|
| POST /api/authors | 201 |
| POST /api/books | 201 |
| POST /api/books | 201 |
| GET /api/authors/4 | 200 |
| GET /api/books | 200 |
| GET /api/books/page?page=0&size=5&sortBy=title&direction=asc | 200 |
| GET /api/books?sortBy=title&direction=asc | 200 |
| GET /api/authors?lazyDemo=true | 200 |
| GET /api/authors | 200 |
| GET /api/books/9 | 200 |
| POST /api/books/9/borrow?failAfterFlush=true | 409 |
| GET /api/books/9 | 200 |
| POST /api/books/8/borrow | 201 |
| POST /api/books/8/borrow | 409 |
| PUT /api/books/9 | 200 |
| PUT /api/books/9 | 409 |
| GET /api/books/9 | 200 |
| DELETE /api/books/9 | 204 |
| GET /api/books/9 | 404 |
