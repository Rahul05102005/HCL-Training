# Day 37 | Role-based security

See [SECURITY-IMPLEMENTATION.md](SECURITY-IMPLEMENTATION.md) for the implementation notes and [DAY37-FINAL-OUTPUT.md](DAY37-FINAL-OUTPUT.md) for the verified result. The collection is also available in [postman/Day37.postman_collection.json](postman/Day37.postman_collection.json).

Register a reader with POST /auth/register. Send HTTP Basic credentials for GET /books and GET /admin/accounts/count. Expect 200 then 403. Admin receives 200 on both. AuthorizationTest checks the stored BCrypt hash. HTTP Basic is for loopback testing only. Use TLS and evaluate CSRF protection before enabling automatic browser credentials.

## Run from HCL-Training

Use Java 21 and Maven 3 in PowerShell. The reactor builds dependencies in order. Once built, each run JAR is standalone. The default isolated H2 database resets when you stop the JVM. 

~~~powershell
mvn -s Sports_tournament/backend/.m2/settings-sportx.xml -f Daily_Tasks/pom.xml -pl day37 -am package
$env:BOOKS_ADMIN_PASSWORD = [Guid]::NewGuid().ToString('N')
java -jar Daily_Tasks/day37/target/day37-run.jar
~~~

Main class: com.hcl.day37.Application. Open [Swagger UI](http://127.0.0.1:8037/swagger-ui.html) or [OpenAPI JSON](http://127.0.0.1:8037/v3/api-docs). Stop with Ctrl+C. Replace package with test to run only the Maven tests.

## Exercise

Import [Day37.postman_collection.json](Day37.postman_collection.json) into Postman and run it in order. Set the Postman password variable to the value of BOOKS_ADMIN_PASSWORD in the shell that launched Java. Admin username is admin.

POST http://127.0.0.1:8037/auth/register with Content-Type application/json

~~~json
{
  "username": "reader",
  "password": "reader-local-only"
}
~~~

Expected: 201 with {"username":"reader","role":"USER"}.

Security flow: client request → SecurityFilterChain → authentication → authorization → controller → service → repository → database. `hasRole("ADMIN")` checks the `ROLE_ADMIN` authority created by `LibraryUsers`. CSRF is disabled for this stateless header-based exercise; production browser deployments require TLS and an explicit CORS policy.




