For the standalone Day 36 JAR, use http://127.0.0.1:8036/swagger-ui.html and the disposable H2 database. Verify edits with a second GET. For the MySQL restart segment use the existing backend as described below.

# Five-minute demo

1. 0:00 Open http://localhost:8080/swagger-ui.html. Expand Tournament and log in through POST /api/v1/auth/login. Authorize with the access token.
2. 0:45 POST /api/v1/tournaments using an existing sport and future dates. Record the 201 ID. Send a blank name to show 400.
3. 1:45 List with size=1 and sort=name. Read X-Total-Elements. GET the ID, then PATCH its name.
4. 2:45 Show the same ID and name in MySQL with SELECT id,name,version FROM tournaments ORDER BY id DESC LIMIT 3. Explain the sport and organizer joins and JpaRepository. Restart against the same schema and repeat GET.
5. 4:15 DELETE only the new empty tournament. Show 204 and then 404 on GET. Renew authorization if needed.
