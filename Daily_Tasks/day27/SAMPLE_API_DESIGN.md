# School Library API

The examples model each book record as one lendable copy. A student borrows a copy through a loan, and a return record closes that loan while preserving its history. Request and response bodies use JSON.

| Resource | HTTP Method | Endpoint | Purpose | Request Body / Parameters | Expected Response | Status Code |
| --- | --- | --- | --- | --- | --- | --- |
| Books | GET | `/api/v1/books` | List copies | Optional `categoryId`, `authorId` | Book array | 200 |
| Books | GET | `/api/v1/books/{bookId}` | Read one copy | Book ID | Book | 200, 404 |
| Books | POST | `/api/v1/books` | Add a copy | Title, authorId, categoryId, shelf | New book and Location | 201, 422 |
| Books | PUT | `/api/v1/books/{bookId}` | Replace catalog details | All four writable fields | Updated book | 200, 404, 422 |
| Books | PATCH | `/api/v1/books/{bookId}` | Change a shelf | Shelf | Updated book | 200, 404, 422 |
| Books | DELETE | `/api/v1/books/{bookId}` | Remove an unused copy | Book ID | Empty body | 204, 404, 409 |
| Students | GET | `/api/v1/students` | List students | Optional search | Student array | 200 |
| Students | POST | `/api/v1/students` | Register a student | Name and student number | New student and Location | 201, 409, 422 |
| Authors | GET | `/api/v1/authors` | List authors | Optional search | Author array | 200 |
| Authors | POST | `/api/v1/authors` | Add an author | Name | New author and Location | 201, 422 |
| Book categories | GET | `/api/v1/categories` | List categories | None | Category array | 200 |
| Book categories | POST | `/api/v1/categories` | Add a category | Name | New category and Location | 201, 409, 422 |
| Book borrowing | POST | `/api/v1/loans` | Borrow an available copy | Student ID, book ID, due date | Open loan and Location | 201, 404, 409, 422 |
| Book borrowing | GET | `/api/v1/loans/{loanId}` | Read the loan receipt | Loan ID | Loan | 200, 404 |
| Book borrowing | GET | `/api/v1/students/{studentId}/loans` | Read a student's loan history | Student ID | Loan array | 200, 404 |
| Book returns | POST | `/api/v1/loans/{loanId}/returns` | Record a return | Loan ID | Return receipt and Location | 201, 404, 409 |
| Book returns | GET | `/api/v1/loans/{loanId}/returns/{returnId}` | Read the receipt | Loan ID and return ID | Receipt | 200, 404 |

## JSON examples

Create or replace a book's catalog details.

```json
{"title":"The Blue Umbrella","authorId":3,"categoryId":2,"shelf":"B-04"}
```

Borrow book 5 for student 12.

```json
{"studentId":12,"bookId":5,"dueDate":"2027-01-12"}
```

The loan response uses 201 and `Location: /api/v1/loans/15`. Creating a return later produces a receipt such as `{"id":8,"loanId":15,"returnedAt":"2027-01-10T10:00:00Z"}`.

```json
{"id":15,"studentId":12,"bookId":5,"dueDate":"2027-01-12","status":"OPEN"}
```

If the copy already has an open loan, the server returns 409.

```json
{"status":409,"title":"Book unavailable","detail":"Book 5 already has an open loan."}
```

Use 400 for malformed JSON, 401 for missing or invalid authentication, and 403 when the caller lacks access. Librarians manage catalog and checkout records. Students can read the catalog and their own history. Opening a loan must check availability atomically. Returning it creates one receipt and makes the copy available again in the same transaction.
