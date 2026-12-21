# Day 36 | Sprint 3 Swagger review

SprintDemoTest signs in and exercises create, patch, read and delete with a temporary tournament. Review the Swagger contract, then run the Postman collection. The same source directory as Day 35 supplies the application.

Use [SWAGGER-DEMO.md](SWAGGER-DEMO.md) for the five-minute script, [SPRINT-RETROSPECTIVE.md](SPRINT-RETROSPECTIVE.md) for the review discussion, [SPRINT-4-BACKLOG.md](SPRINT-4-BACKLOG.md) for planned security work and [DAY36-FINAL-OUTPUT.md](DAY36-FINAL-OUTPUT.md) for the verified result.

## Run from HCL-Training

Use Java 21 and Maven 3 in PowerShell. The reactor builds dependencies in order. Once built, each run JAR is standalone. The default isolated H2 database resets when you stop the JVM. The demo profile uses the existing SportX seeder and Hibernate create-drop against H2 only. Never point this profile at persistent data. Use the normal backend for MySQL.

~~~powershell
mvn -s Sports_tournament/backend/.m2/settings-sportx.xml -f Sports_tournament/core-java/pom.xml install -DskipTests
mvn -s Sports_tournament/backend/.m2/settings-sportx.xml -f Daily_Tasks/pom.xml -pl day36 -am package
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:SPORTX_JWT_SECRET = [Convert]::ToBase64String($bytes)
java -jar Daily_Tasks/day36/target/day36-run.jar
~~~

Main class: com.sportx.backend.SportXBackendApplication. Open [Swagger UI](http://127.0.0.1:8036/swagger-ui.html) or [OpenAPI JSON](http://127.0.0.1:8036/v3/api-docs). Stop with Ctrl+C. Replace package with test to run only the Maven tests. The verified Day 36 test run passed 1 test with no failures.

## Exercise

Import [Day36.postman_collection.json](Day36.postman_collection.json) into Postman and run it in order. Set the Postman password variable to local-review-only or your SPORTX_DEMO_PASSWORD override.

POST http://127.0.0.1:8036/api/v1/auth/login with Content-Type application/json

~~~json
{
  "username": "admin",
  "password": "local-review-only"
}
~~~

Expected: 200 with data.accessToken and data.refreshToken. Use the access value in Swagger Authorize.



## SportX and review notes

# Sprint 3

Use DEMO-GUIDE.md during the review. SPRINT-3-REVIEW.md covers design questions. RETROSPECTIVE.md tracks follow-up work.

