# SportX database

## Database and schema management

The backend now uses **MySQL 8** and the database **`sportx_db`**. Flyway is the only schema manager used by the Spring Boot application. Its versioned migrations live in `backend/src/main/resources/db/migration/` (`V1__create_sportx_schema.sql`, `V2__normalize_standings_and_query_indexes.sql`, and `V3__align_standing_form_result_column.sql`); Hibernate is set to `validate`, so it checks entity mappings without creating, altering, dropping, or recreating tables.

The application schema follows the backend entities. It includes the entities actually used by JPA: roles, users, sports, tournaments, teams, players, venues, fixtures, matches, score events, standings, and announcements. There is no separate referee table: referees are users with the referee role. There is no separate registration table: a team is registered to a tournament through `teams.tournament_id`. Notifications and referee assignments are not JPA entities in this application and are not created by the migration.

The older hand-authored `schema.sql`, `seed.sql`, `indexes.sql`, and reporting/query scripts are training/reference scripts with a different set of columns and relationships. Do not run them to initialize the Spring Boot database. The Day 21 SQL examples are also separate training artifacts. For the running application, use Flyway migrations only.

## Tables and relationships

| Table | Purpose and key relationships |
| --- | --- |
| `roles` | Unique role names used by users. |
| `users` | Accounts with a unique username and email, a BCrypt password hash, and a required role. |
| `sports` | Sport type, category, squad limits, duration, and rule configuration. |
| `venues` | Match venue details and availability. |
| `tournaments` | Tournament details; each belongs to one sport and one organizer. |
| `teams` | Tournament entries; each belongs to one tournament and may have a manager. |
| `players` | Players on a team; jersey number is unique within that team when supplied. |
| `fixtures` | Scheduled pairing; references a tournament, home and away teams, and optional venue/referee user. |
| `matches` | Score/status record; a unique `fixture_id` makes the fixture-to-match relationship one-to-one. |
| `score_events` | Match timeline events, with team and optional player references. |
| `standings` | One row per tournament/team pair, with calculated results and ranking values. |
| `announcements` | Tournament announcements with an author account. |

Primary keys are generated `BIGINT` IDs. Foreign keys prevent orphan references. Tournament-owned teams, fixtures, standings and announcements cascade when the tournament is intentionally deleted; dependent match and event records follow their owner. Optional references such as team managers, assigned referees, venues, match winners and event players are set to `NULL` when their referenced record is removed. Organizer, role and announcement-author references are restricted while in use.

## Database constraints and indexes

The Flyway migration includes required fields, unique usernames/emails/role names, one match per fixture, one standing per tournament/team, and scoped team-name/short-name and jersey-number uniqueness. It checks date order, squad limits, scores, match/event minutes, team pairings, allowed status/category values, nonnegative standings, and standings arithmetic. Defaults cover statuses, active/eligibility flags, scores, and result totals.

Indexes cover common repository lookups: teams by tournament and registration status; fixtures by tournament/date, venue/time, and team/time; matches by status; players by team; announcements by tournament/recent date; score events by match/minute; and standings by tournament/rank.

## Setup

1. Install MySQL Server 8.0.16 or later and ensure its Windows service is running. The application database is `sportx_db` on `localhost:3306`.

   ```sql
   CREATE DATABASE IF NOT EXISTS sportx_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
   ```

   The statement preserves an existing database. Do not run destructive reset scripts against an existing SportX database.

2. Create a local application account named `sportx_user` with privileges scoped to `sportx_db`. Store the connection settings outside the OneDrive project folder at `%LOCALAPPDATA%\SportX\sportx.env`. The expected keys are documented in `Sports_tournament/.env.example`; the startup helper reads the private file into the backend process. Spring Boot itself does not load `.env` files automatically.

   Use a generated JWT secret of at least 32 bytes and do not commit the private environment file.

3. Start the complete project from `Sports_tournament`:

   ```powershell
   .\start-sportx.bat
   ```

On first startup against an empty `sportx_db`, Flyway applies the versioned migration and Hibernate validates the result. The development profile then seeds demo data through the existing `DataSeeder`, which hashes passwords using Spring Security's BCrypt `PasswordEncoder`. Test profile uses isolated in-memory H2 and does not contact MySQL. Production profile does not insert demo data.

## Existing database safety

Flyway baseline-on-migrate is disabled and Flyway clean is disabled. If `sportx_db` already contains tables but no Flyway history, startup will stop instead of marking the existing schema as current or changing it. This is intentional: the old SQL schema does not match the application's JPA entities. Before converting a populated database, take a verified backup, inspect its actual columns and data, and prepare a reviewed migration from that schema. V1 creates new tables and contains no `DROP`, `TRUNCATE`, or data-delete statements; do not apply it to an existing database by manually creating a Flyway history row.

## Sample data

See `database/sample-data/README.md`. The development/test `DataSeeder` is the sample-data source so user passwords are BCrypt-hashed in Java rather than stored as plaintext in SQL. It creates demo accounts and tournament examples only in `dev` and `test` profiles.

## Migration commands

Flyway runs automatically on application startup. New schema changes should be added as the next numbered migration, for example `V2__add_match_referee_notes.sql`; do not edit an already-applied migration. Use a MySQL 8 development database to validate a migration before deploying it. Do not use `ddl-auto=update`, `create`, `create-drop`, Flyway `clean`, or the older reference DDL scripts against a database with data to preserve.

## Verify the connection

Successful startup logs show Flyway applying or validating migrations, followed by a started Spring Boot application. Check the database directly:

```sql
USE sportx_db;
SHOW TABLES;
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM tournaments;
```

Then check the REST API at `http://localhost:8080/api/v1/tournaments` and Swagger at `http://localhost:8080/swagger-ui.html`. The frontend continues to call Spring Boot REST endpoints; it has no direct database connection.
