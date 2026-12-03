# College Registration ER Diagram

This diagram represents the final 3NF schema documented in `NormalisationWorksheet.md`. Under the sample assumptions, a faculty member can teach several courses, and students register for several courses through the Registration junction table.

```mermaid
erDiagram
    STUDENT ||--o{ REGISTRATION : makes
    COURSE ||--o{ REGISTRATION : includes
    FACULTY ||--o{ COURSE : teaches

    STUDENT {
        string student_id PK
        string student_name
        string student_email UK
    }
    FACULTY {
        string faculty_id PK
        string faculty_name
        string faculty_email UK
    }
    COURSE {
        string course_id PK
        string course_name
        string faculty_id FK
        decimal course_fee
    }
    REGISTRATION {
        string registration_id PK
        string student_id FK
        string course_id FK
        date registration_date
        string payment_status
        string student_id_course_id UK
    }
```

The unique pair constraint is `(student_id, course_id)`, represented as a combined label because Mermaid ER attributes do not express composite constraints portably. No 1:1 relationship is supported by this example. All FK directions and cardinalities match the normalized tables.
