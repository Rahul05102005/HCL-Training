# Day 34 | Product Management API

[Final report](DAY34-FINAL-OUTPUT.md) ? [Prompt](AI-PROMPT.md) ? [Code review](AI-USAGE.md) ? [Postman](postman/Products-API.postman_collection.json)

## Run locally

Use JDK 21, Maven and MySQL 8. From this directory, run `mvn test` for isolated H2 tests. To run the server, create an empty schema in MySQL with `CREATE DATABASE hcl_day34 CHARACTER SET utf8mb4;`. Use an account with schema migration and data permissions on this database. Keep it separate from SportX.

```powershell
$env:DAY34_URL = 'jdbc:mysql://localhost:3306/hcl_day34'
$env:DAY34_USER = Read-Host 'MySQL username'
$env:DAY34_PASSWORD = (Get-Credential -UserName $env:DAY34_USER -Message 'MySQL password').GetNetworkCredential().Password
mvn package
java -jar target/day34-run.jar
```

Flyway creates the table and inserts two samples once. Hibernate validates the schema at startup. Visit http://127.0.0.1:8034/swagger-ui.html or run the following in another PowerShell window.

```powershell
$api = 'http://127.0.0.1:8034/api/products'
$body = '{"name":"Practice Mat","description":"Foam","category":"Fitness","price":450.00,"quantity":3}'
$item = Invoke-RestMethod $api -Method Post -ContentType application/json -Body $body
Invoke-RestMethod "$api/$($item.id)" -Method Patch -ContentType application/json -Body '{"quantity":0}'
Invoke-RestMethod "$api/search?q=fitness"
Invoke-RestMethod "$api/page?page=0&size=1"
Invoke-RestMethod "$api/$($item.id)" -Method Delete
```

Import the linked JSON into Postman. Run the whole collection in order with the default baseUrl. Creation stores productId and productName. The final requests delete that product and confirm a 404. Stop the server with Ctrl+C.

## How to review generated code

An AI coding assistant suggests code from a prompt and the project context. In Copilot Chat, supply the linked prompt and ask first for the entity and repository, then the DTOs and finally the service and controller. Compare its output with the review draft. Codex performed this exercise here.

* Keep actions in HTTP methods. GET lists or reads, POST creates, PUT replaces all five writable fields, PATCH changes only supplied fields and DELETE removes a record. The controller uses constructor injection through Lombok so dependencies are explicit.
* Name, description and category must be nonblank. Price must be positive with up to two decimal places. Quantity is a whole number from zero upward. ID and timestamps belong to the server. Duplicate names give 409. Advice maps invalid input to 400, missing rows to 404 and unexpected failures to 500.
* GET `/api/products` returns an array with X-Total-Count. Use page and size to walk all records. The default is page 0 with 20 items, maximum 100. `/page` and `/search?q=ball` return content plus page metadata. Search matches name or category without case sensitivity.
* A service transaction keeps lookup and mutation together. A database constraint protects unique names even if two inserts race. Read-only service methods map entities to DTOs before leaving the transaction. Check failure paths as carefully as successful saves.
