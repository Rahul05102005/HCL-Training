# Relational Database Notes

## Tables and keys

A relational database stores related information in tables. A row is one item (for example, one student); columns describe its attributes (student ID, name, email). Each column has a defined type, and each row should be identifiable.

- **Primary key (PK):** The chosen identifier for each row. It is unique and not null, such as `student_id`.
- **Candidate key:** Any minimal column or column set that can uniquely identify a row. For example, both `student_id` and a unique student email might be candidates; choose one as PK and enforce the other with `UNIQUE` if appropriate.
- **Foreign key (FK):** A column whose value references a key in another table. `Registration.student_id` must refer to an existing `Student.student_id`.
- **Unique constraint:** Prevents duplicate values (or duplicate combinations), such as one registration per student/course pair in the one-term example.

The FK connects records. It also prevents a child row from pointing to a parent that does not exist. A nullable FK represents an optional relationship; a `NOT NULL` FK represents a required one.

## Relationship types

1. **One-to-one (1:1):** Each person has at most one passport, and each passport belongs to one person. The passport table can store a unique FK to person.
2. **One-to-many (1:N):** One faculty member teaches several courses; each course in this simplified rule has one faculty member. Put `faculty_id` as an FK on `Course`.
3. **Many-to-many (M:N):** Students take many courses and each course has many students. A junction table such as `Registration(student_id, course_id, registration_date, ...)` stores one row per student/course association. Its FKs point to both parent tables.

## Normalization

Normalization organizes facts so that one fact is stored in one appropriate place. This reduces contradictions and unwanted side effects.

- **1NF:** Each cell contains one atomic value; no list of courses in one cell; rows have a key.
- **2NF:** The table is in 1NF and every non-key attribute depends on the whole of every candidate key, not only part of a composite key. A single-column key cannot have a partial dependency.
- **3NF:** The table is in 2NF and non-key attributes do not depend transitively on a key through another non-key attribute. For example, store faculty email in Faculty, rather than repeating it through Course in each registration.

Poorly structured tables can cause:

- **Insertion anomaly:** Cannot add a course until someone registers for it.
- **Update anomaly:** A faculty email is copied to many rows and only some copies are updated.
- **Deletion anomaly:** Removing the last registration accidentally removes the only copy of course or faculty details.

Separating independently maintained facts lets them be inserted, updated, or deleted without damaging unrelated facts.

## RDBMS and NoSQL

| Topic | Relational database (RDBMS) | NoSQL database |
|---|---|---|
| Data structure | Tables with rows and columns | Documents, key/value pairs, graph nodes, or wide-column records |
| Schema | Usually defined and constrained | Often flexible or varied by record (depends on product) |
| Relationships | Foreign keys and joins are natural | Often embedded, denormalized, or linked by application logic |
| Transactions | Strong multi-row/table transactions are common | Capabilities differ by database; many support transactions with product-specific scope |
| Querying | SQL and joins | Product-specific query/API; some support SQL-like languages |
| Scaling | Vertical scaling and distributed options | Often designed for horizontal distribution, depending on product |
| Good fit | Registrations, payments, inventory, and other structured data with integrity rules | Large or rapidly changing document data, event streams, or key-based access patterns at distributed scale |

Choose an RDBMS when important relationships, constraints, and multi-step transactions must remain consistent, such as enrollment with payments. Choose NoSQL when its data model and access pattern fit better, such as storing variable product metadata or high-volume event documents. Neither category is automatically faster or better for every system.
