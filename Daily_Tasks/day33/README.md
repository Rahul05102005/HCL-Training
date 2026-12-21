# Day 33 | Spring Data JPA Part 2

[Final output and measurements](DAY33-FINAL-OUTPUT.md) | [Postman collection](postman/Books-API.postman_collection.json) | [MySQL queries](database/sample-queries.sql)

This is a standalone Java 21 / Spring Boot 3.3.4 Maven project. Day 32 stored the author as a string. Here each book references one author row. The two days have independent Flyway histories.

## Start the application

In MySQL 8 create a fresh schema with **CREATE DATABASE hcl_day33 CHARACTER SET utf8mb4**. Give your local training user DDL and DML permissions on that database. Never point this application at Day 32 or SportX. No existing schema needs to be reset.

In PowerShell from HCL-Training:

~~~powershell
Set-Location Daily_Tasks/day33
$env:DAY33_URL = 'jdbc:mysql://localhost:3306/hcl_day33'
$env:DAY33_USER = 'your_mysql_user'
$env:DAY33_PASSWORD = (Get-Credential -UserName $env:DAY33_USER -Message 'MySQL password').GetNetworkCredential().Password
mvn package
java -jar target/day33-run.jar
~~~

Use **mvn test** to run isolated H2 tests. The normal application always connects to MySQL. On this machine an alternative build command is **mvn -s ../../Sports_tournament/backend/.m2/settings-sportx.xml package**. Main class: com.hcl.day33.Day33Application. Flyway installs V1 through V4. Hibernate validates the resulting schema. Stop Java with Ctrl+C.

[Swagger UI](http://127.0.0.1:8033/swagger-ui/index.html) | [OpenAPI](http://127.0.0.1:8033/v3/api-docs) | [First page](http://127.0.0.1:8033/api/books/page?page=0&size=5&sortBy=title&direction=asc)

## Review walkthrough

Run the collection in order. It creates an author and two books with fresh identifiers. It leaves the successful loan and audit rows for inspection. Run the SQL script in the same database. The first page and counts will change after adding rows.

| Request | Purpose |
|---|---|
| POST /api/authors | Create an author with name and unique email |
| GET /api/authors | Authors and their books via fetch join |
| GET /api/authors?lazyDemo=true | Same DTOs via deliberately lazy collection reads |
| GET /api/authors/{id} | One author and their titles |
| POST /api/books | Create a book with authorId |
| GET /api/books?sortBy=title&direction=desc | Sorted list |
| GET /api/books/{id} | Current stock and version |
| PUT /api/books/{id} | Replace all editable fields and supply current version |
| DELETE /api/books/{id} | 204 for an unborrowed book. Borrow history blocks deletion |
| GET /api/books/page?page=0&size=5&sortBy=title&direction=asc | First page |
| POST /api/books/{id}/borrow | Borrow one copy |
| POST /api/books/{id}/borrow?failAfterFlush=true | Local rollback demonstration |

Example POST /api/authors:

~~~json
{"name":"Anita Rao","email":"anita@example.org"}
~~~

Use the returned ID for authorId in POST /api/books. The example assumes ID 4.

~~~json
{"title":"Java Basics","isbn":"9780123456789","price":399,"availableCopies":2,"authorId":4}
~~~

For PUT include the version from the most recent GET. Send {"borrower":"Ravi"} to the borrow endpoint. A successful POST returns 201. Invalid fields return 400, missing IDs return 404 and conflicts return 409. The failure flag and lazyDemo parameter are teaching tools on this loopback application.

## Mapping and fetching

- **One-to-one** means a unique link, such as a SportX match referencing its fixture.
- **Many-to-one** means many books can share the same author. Book.author owns author_id via @JoinColumn. Changing this field updates the foreign key.
- **One-to-many** is the inverse Author.books collection. mappedBy names the Java field author. Book.apply keeps the old and new author collections in sync. Responses flatten the author ID and name to avoid recursive JSON.
- **Many-to-many** means each student can attend several courses and each course has several students. Student.courses owns the student_courses join table. Course.students uses mappedBy. LibraryTest.enrollmentPersists adds a link, flushes, clears the entity manager and verifies both sides.
- **Cascade** passes selected operations to related rows. PERSIST saves new children with a new parent. MERGE copies detached state and REMOVE deletes children. ALL includes them all. Only PERSIST is enabled on Author.books. No delete cascade crosses into shared authors or courses.
- **LAZY** defers loading until access. **EAGER** requires the relationship to be loaded, possibly in extra queries. DTO mapping happens inside transactions with open-in-view disabled.

## Measure query cost

Compare the two author requests in the SQL console. Accessing one lazy collection per author after the initial query gives 1 + N queries. The optimized JPQL is **select distinct a from Author a left join fetch a.books order by a.id**. LEFT JOIN keeps authors with no books. DISTINCT avoids repeated parent objects. The test compares results and counts prepared statements on separate transactions.

Pageable describes the requested window. PageRequest builds it from a zero-based index, size 1 to 100 and Sort. Page supplies the content, total rows, total pages and first/last flags. Supported fields are id, title, isbn, price and availableCopies. ID breaks ties. The paged query fetches the to-one author using an entity graph. A collection fetch join would multiply rows and distort pagination.

## Transactions and competing writes

@Transactional lets Spring commit the inventory change and borrow record together. Propagation determines how methods share transactions. REQUIRED joins the caller's transaction or starts one. BorrowService uses it for stock and loan writes. REQUIRES_NEW suspends the outer transaction and commits the independent attempt through BorrowAudit. This requires another database connection. The audit contains a book ID without a foreign key so it need not wait on an inventory lock.

Flushing sends SQL before commit. The demo throws BorrowException after the update has reached the database. Rollback restores the stock and version and leaves no new loan. The attempt remains. Runtime exceptions and errors roll back by default. For checked exceptions use rollbackFor when rollback is required.

@Version adds the previously read version to Hibernate's UPDATE predicate. One concurrent writer succeeds and the stale one updates zero rows, causing an optimistic locking exception. Two worker transactions synchronize after loading the same version. The second waits for the first commit before flushing. Separately, the Postman stale PUT verifies the HTTP 409 response. Always reload and reconcile the current book before retrying.

## Recorded examples

**POST http://127.0.0.1:8033/api/books** -> 201

~~~json
{
  "id": 8,
  "title": "Review A",
  "isbn": "1797832356303",
  "price": 149,
  "availableCopies": 1,
  "authorId": 4,
  "authorName": "Review Author",
  "version": 0
}
~~~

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

**PUT http://127.0.0.1:8033/api/books/9** -> 409

~~~json
{
  "status": 409,
  "error": "Conflict",
  "message": "Book changed. Reload the latest version and retry.",
  "path": "/api/books/9"
}
~~~
