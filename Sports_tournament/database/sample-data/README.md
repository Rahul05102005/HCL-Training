# Sample data

The backend's existing `DataSeeder` creates the SportX demo roles, BCrypt-hashed demo accounts, sports, venues, tournaments, teams, players, fixtures, scores, and standings when it starts with the `dev` profile. It is also enabled in the `test` profile for the existing integration tests. Demo accounts are not added by Flyway SQL and are not seeded in production.

This keeps password creation inside the configured `PasswordEncoder` and keeps sample records aligned with application logic and foreign keys. The demo password used by the development seeder is `password123`; it is encoded before storage. Change or remove the demo accounts before exposing a development database to other users.
