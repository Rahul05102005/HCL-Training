# Application migration location

The application's versioned MySQL migrations live in `../../backend/src/main/resources/db/migration/`, where Spring Boot Flyway discovers them. This folder is a navigation note only; SQL migrations are kept in one canonical location to avoid duplicate schema definitions.

Add future changes as the next Flyway version, such as `V2__add_match_notes.sql`. Never edit a migration that has already been applied to a shared database.
