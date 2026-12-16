# Start SportX on Windows

SportX runs as a React frontend, a Spring Boot API, and a MySQL 8 database. MySQL stores the application schema in `sportx_db`; Flyway applies and validates the versioned SQL migrations when the backend starts.

## One-time setup

1. Ensure MySQL Server 8 is installed and the `MySQL80` service is available.
2. Create the `sportx_user` MySQL account with the database-scoped privileges required by Flyway and the application. The account must be able to connect to `sportx_db` on `localhost:3306`.
3. Store the connection settings in `%LOCALAPPDATA%\SportX\sportx.env`. Keep this file out of source control and cloud-synced folders. Use the keys and URL from `.env.example`; put the database password and a random JWT secret of at least 32 bytes in this local file.
4. Run `start-sportx.bat` from this folder.

The starter reads the local configuration file into the backend process without printing the password. It starts MySQL if the service is stopped and Windows permissions allow it, opens a backend terminal, waits briefly for the API, and then starts the frontend if it is not already running.

## URLs

- Frontend: <http://localhost:5173>
- Backend API: <http://localhost:8080/api/v1>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

The Vite development server proxies `/api` requests to the backend on port 8080. The frontend never connects directly to MySQL.

## Stop SportX

Press `Ctrl+C` in the backend and frontend terminal windows. MySQL is a Windows service and remains running; stop `MySQL80` separately from Windows Services only if you want to stop the database service as well.

## Database safety

Startup does not drop or recreate `sportx_db`, clear tables, or reset MySQL users. Flyway uses the SQL files in `backend/src/main/resources/db/migration`, with Hibernate set to validate the resulting schema. If Flyway reports a failed migration, keep the database intact and inspect its status before attempting any recovery.
