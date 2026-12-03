# Day 18: Relational Database Concepts

## Objective

Learn relational database structure and normalization, then apply those ideas to a college registration example and to the actual Sports Tournament core Java model.

## What is included

- `RelationalDatabaseNotes.md` explains keys, relationships, normalization, and RDBMS vs NoSQL.
- `NormalisationWorksheet.md` works from a repeated flat registration table through 1NF, 2NF, and 3NF.
- `CollegeRegistrationERD.md` diagrams the final normalized college design.
- `ProjectERD.md` diagrams a proposed relational mapping for the existing SportX core domain.
- `DatabaseDesignExplanation.md` explains the SportX keys, relationships, and assumptions.
- `college-schema.sql` and `ValidateCollegeSchema.js` execute and check the final college schema in an in-memory SQLite database; captured results are in `output/schema-validation.txt`.

## College normalization summary

The sample flat table repeats student, course, and faculty attributes on every registration. It is decomposed into `Student`, `Faculty`, `Course`, and `Registration`. Registration preserves the registration identifier, date, and payment status. Its ER diagram is in `CollegeRegistrationERD.md`.

## SportX design and implementation status

The Java core currently stores domain objects in `InMemoryRepository`; no SQL schema, ORM annotations, JDBC setup, or Core DB Entities list is present in the inspected project files. The project ERD is therefore a proposed relational mapping of the implemented domain associations, not a claim that a database exists. See `ProjectERD.md` and `DatabaseDesignExplanation.md`.

## Verification

Documentation consistency and key/cardinality checks are recorded in `TestResults.md`. The college DDL and sample data were executed against Node.js's built-in in-memory SQLite API; it reported the expected rows and rejected invalid references and duplicate registrations. No project database dependency or existing application file was changed.

## Conclusion

Normalization places each fact in a suitable table, while primary and foreign keys keep related records connected and consistent.
