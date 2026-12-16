# Day 27 – REST Design Principles

I practised turning everyday tasks into resource-based HTTP requests. The [school library design](SAMPLE_API_DESIGN.md) is a small example. The [SportX design](REST_API_DESIGN.md) applies the same ideas to the tournament project.

## Run the Java example

With the SportX backend running, use Java 21 to run the example from the repository root. It sends a GET request to the existing tournaments endpoint and prints the status and JSON response.

```powershell
java Daily_Tasks/day27/RestApiExample.java
```

If SportX uses another port, pass its base URL after the file path.

## HTTP methods

| Method | When to use it | Example |
| --- | --- | --- |
| GET | Read a resource or list. | `GET /api/v1/books/5` |
| POST | Create a member of a collection. | `POST /api/v1/books` |
| PUT | Replace the complete writable representation at a known URL. | `PUT /api/v1/books/5` with all writable fields |
| PATCH | Change selected fields. | `PATCH /api/v1/books/5` with a new shelf location |
| DELETE | Remove a resource. | `DELETE /api/v1/books/5` |

## Status codes

| Code | When to use it | Example |
| --- | --- | --- |
| 200 OK | A successful request with a response body. | A book was found. |
| 201 Created | A request created a resource. Include its URL in Location when available. | A loan was created. |
| 204 No Content | The request succeeded and has no response body. | A book was deleted. |
| 400 Bad Request | The request cannot be read or parsed. | The JSON is malformed. |
| 401 Unauthorized | Authentication is missing or invalid. Include the applicable authentication challenge. | The bearer token expired. |
| 403 Forbidden | The caller lacks permission. | A viewer attempts to schedule a match. |
| 404 Not Found | The requested resource cannot be found. | Book 999 does not exist. |
| 409 Conflict | The request conflicts with current state. | Someone already borrowed the last available copy. |
| 422 Unprocessable Content | The request is readable but violates a validation rule. Also commonly called Unprocessable Entity. | A due date is earlier than the loan date. |
| 500 Internal Server Error | Something unexpected failed on the server. | A service crashes while saving a valid request. Return a generic error body. |

## Design rules

- A resource is a thing the API describes. Put the operation in the HTTP method and use plural nouns for collections, as in `POST /api/v1/loans`.
- Nest a collection when the parent provides useful context, as in `GET /api/v1/teams/7/players`. Give a player its own short URL for direct updates.
- Use `/api/v1` to identify the contract version. A breaking change can use `/api/v2` while existing clients keep using v1.
- A safe method asks for a read. Calling GET must never create a loan. An idempotent method has the same intended effect when repeated. GET, PUT, and DELETE are idempotent. A repeated DELETE might return 404 after an initial 204. POST and PATCH do not guarantee idempotency, although setting a field to a fixed value can make a particular PATCH idempotent.
- Stateless requests carry the information needed to handle them. For a protected route, the client sends its bearer token each time. The server still stores resources such as loans and scores.
- HATEOAS means a response can include links that help the client discover related resources or available actions. A loan could include a `return` link pointing to `/api/v1/loans/15/returns` while it is open.

## Ten endpoints to improve

| Incorrect endpoint | What goes wrong | Improved endpoint | Method | Success |
| --- | --- | --- | --- | --- |
| `GET /deleteBook?id=5` | A safe read deletes data. | `/api/v1/books/5` | DELETE | 204 |
| `POST /getAllStudents` | Listing requires no write. | `/api/v1/students` | GET | 200 |
| `GET /createUser` | A GET creates an account. | `/api/v1/users` | POST | 201 |
| `POST /updateBook?id=10` | The update scope is unclear. | `/api/v1/books/10` | PATCH | 200 |
| `GET /book/5` | The collection name is singular and the version is absent. | `/api/v1/books/5` | GET | 200 |
| `GET /findBooksByAuthor?id=3` | A read filter is expressed as an action. | `/api/v1/books?authorId=3` | GET | 200 |
| `PUT /addCategory` | The client is requesting a new server-assigned ID. | `/api/v1/categories` | POST | 201 |
| `DELETE /loans/15` to record a return | Deletion removes borrowing history. | `/api/v1/loans/15/returns` | POST | 201 |
| `PUT /books/5` with only a shelf field | A full replacement is being used for a partial edit. | `/api/v1/books/5` | PATCH | 200 |
| `GET /schools/1/libraries/2/authors/3/books/5` | Unnecessary ancestors make a direct lookup harder. | `/api/v1/books/5` | GET | 200 |
