# Application schema source

The canonical schema for the Spring Boot application is created by Flyway at `../../backend/src/main/resources/db/migration/V1__create_sportx_schema.sql`. Do not maintain a second copy of the runtime schema here.

The Day 21 SQL files in this folder are retained as separate training examples for the older hand-written SQL design. They do not match every JPA column and are not part of application startup. See `database/README.md` before running legacy/reference SQL.
