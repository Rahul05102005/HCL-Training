# Day 38 | JWT and refresh grants

See [JWT-FLOW.md](JWT-FLOW.md) for the sequence and [DAY38-FINAL-OUTPUT.md](DAY38-FINAL-OUTPUT.md) for tested evidence. Collections are available in [postman/Day38.postman_collection.json](postman/Day38.postman_collection.json) and [postman/SportX.postman_collection.json](postman/SportX.postman_collection.json).

Use the same account store and policy as Day 37. This application uses bearer tokens. The login response has accessToken, refreshToken and expiresIn at the top level. POST /auth/refresh and /auth/logout take {"refreshToken":"<current value>"}. Refresh consumes a grant and logout revokes it. JwtFlowTest exercises invalid, expired and tampered tokens.

## Run from HCL-Training

Use Java 21 and Maven 3 in PowerShell. The reactor builds dependencies in order. Once built, each run JAR is standalone. The default isolated H2 database resets when you stop the JVM. 

~~~powershell
mvn -s Sports_tournament/backend/.m2/settings-sportx.xml -f Daily_Tasks/pom.xml -pl day38 -am package
$env:BOOKS_ADMIN_PASSWORD = [Guid]::NewGuid().ToString('N')
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:BOOKS_KEY = [Convert]::ToBase64String($bytes)
java -jar Daily_Tasks/day38/target/day38-run.jar
~~~

Main class: com.hcl.day38.Application. Open [Swagger UI](http://127.0.0.1:8038/swagger-ui.html) or [OpenAPI JSON](http://127.0.0.1:8038/v3/api-docs). Stop with Ctrl+C. Replace package with test to run only the Maven tests.

## Exercise

Import [Day38.postman_collection.json](Day38.postman_collection.json) into Postman and run it in order. Set the Postman password variable to the value of BOOKS_ADMIN_PASSWORD in the shell that launched Java. Admin username is admin.

POST http://127.0.0.1:8038/auth/login with Content-Type application/json

~~~json
{
  "username": "admin",
  "password": "<BOOKS_ADMIN_PASSWORD>"
}
~~~

Expected: 200 with the token pair. Send Authorization: Bearer <accessToken> to GET /auth/me.



## SportX and review notes

# Stateless access and revocation

SportX uses /api/v1/auth and the library uses /auth on port 8081. POST /login with {"username":"admin","password":"<local password>"}. SportX accepts email in username and wraps results in data. Send Authorization: Bearer <token> on protected requests.

The JWT header identifies the signing algorithm. Its readable payload contains subject and expiry. The signature protects integrity. Keep SPORTX_JWT_SECRET and BOOKS_KEY separate, random and external. OncePerRequestFilter verifies the signature and expiry, loads current authorities and sets the request security context. STATELESS disables session-based authentication.

Access lasts five minutes. Send {"refreshToken":"<current value>"} to POST /refresh to consume the old grant and issue a new pair. Only SHA-256 digests of random refresh values persist. A conditional delete allows one winner. POST /logout consumes the grant and returns 204. Access remains valid until expiry. Earlier JWTs require signing in again after this upgrade.

Import SportX.postman_collection.json into Postman. Use an isolated seeded database, set password to the demo password and expired to a real token older than five minutes under the same key. Run in order. Team 1 must belong to someone other than player1. Only the temporary tournament created by this run is targeted for deletion.

