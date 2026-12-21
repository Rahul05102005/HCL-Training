# Suggested commit sequence

Run from the repository root in PowerShell after reviewing git status. The shared library is introduced in Day 32. The contract is a snapshot of the final API. Some intermediate commits depend on changes staged later. Use git diff --cached before each commit.

~~~powershell
$backend = 'Sports_tournament/backend/src'
$java = "$backend/main/java/com/sportx/backend"
$test = "$backend/test/java/com/sportx/backend"

git add Daily_Tasks/day31 "$java/config/OpenApiConfig.java" "$backend/main/resources/application.yml"
git commit -m "day-31: api-documentation"

git add Daily_Tasks/day32
git commit -m "day-32: spring-data-jpa"

git add Daily_Tasks/day33 "$java/entity" "$java/exception" "$backend/main/resources/db/migration/V4__concurrent_updates.sql"
git commit -m "day-33: spring-data-jpa"

git add Daily_Tasks/day34 "$java/controller/TeamController.java" "$java/dto/team" "$java/repository/PlayerRepository.java"
git commit -m "day-34: ai-integration-spring-boot"

git add Daily_Tasks/day35 "$test/TournamentControllerTest.java" "$java/service/MatchService.java"
git commit -m "day-35: project-build-day"

git add Daily_Tasks/day36 Sports_tournament/docs/day15/product-backlog.md
git commit -m "day-36: sprint-3-review"

git add Daily_Tasks/day37 "$java/config/SecurityConfig.java" "$java/controller/MatchController.java" "$java/security/SecurityEvaluator.java" "$test/SportXQualityIntegrationTest.java"
git commit -m "day-37: authentication-authorization"

git add Daily_Tasks/day38 "$java/controller/AuthController.java" "$java/controller/UserController.java" "$java/service/AuthService.java" "$java/security" "$java/dto/auth" "$backend/main/resources/db/migration/V5__refresh_grants.sql" "$test/AuthControllerTest.java" Sports_tournament/frontend/src/api/client.ts Sports_tournament/frontend/src/components/Navbar.tsx Sports_tournament/README.md
git commit -m "day-38: jwt-authentication"
~~~
