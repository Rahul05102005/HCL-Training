# Testing and verification report

## Executed in this audit

- Inspected project structure, Maven POMs, frontend package manifest, Vite proxy, representative React/Redux/API source, Spring profile configuration, SQL artifacts, and existing test file paths.
- `mvn -s <temporary-settings> -f core-java/pom.xml install` — **passed**; 9 tests, 0 failures/errors/skips. A temporary Maven settings file pointed the local repository at the existing `backend/.m2/repository`, because the environment's global Maven settings point to an unwritable `C:\.m2` path.
- `mvn -s <temporary-settings> -f backend/pom.xml test` — **not completed**. Backend main and test sources compiled, but Surefire could not download `junit-platform-launcher:1.10.3` from Maven Central (`Permission denied: getsockopt`). No backend test result is claimed.
- After the security configuration edits, an offline backend `test-compile` attempt failed inside javac while closing compiler resources and opening a cached Tomcat JAR (`Fatal Error: Cannot close compiler resources`). This environment-level failure means the final Java config edit could not be recompiled here.
- `npm run build` in `frontend/` — **passed**; TypeScript check passed and Vite transformed 1,582 modules and emitted production assets. Bundling took about 1m36s.
- No browser/API integration, Docker, or responsive-layout command was executed.

## Tests present by source inspection

- Core Java: `core-java/src/test/java/com/sportx/core/CoreJavaTest.java` (JUnit 5).
- Backend: `backend/src/test/java/com/sportx/backend/` includes auth controller, match service and application test files.
- Frontend: no test files or test script found in `frontend/package.json`.
- Browser E2E: no Playwright configuration or tests found.

## Verification still required

Run from the project root (with JDK 21 and Maven available):

```powershell
mvn -f core-java/pom.xml test
mvn -f backend/pom.xml test
npm --prefix frontend run build
```

The backend POM depends on `com.sportx:sportx-core-java:1.0.0-SNAPSHOT`, while the core module is separate and has no root aggregator. Build/install the core module first if Maven cannot resolve it:

```powershell
mvn -f core-java/pom.xml install
mvn -f backend/pom.xml test
```

Then manually verify login, role restrictions, create tournament, register team, create/schedule match, submit/finalize score, validation errors, refresh/expired-token behavior, and narrow/mobile/desktop layouts against a running H2 dev backend. Add frontend unit and Playwright tests before claiming those workflows are covered automatically.

## Results

Core Java tests and frontend production build passed. Backend tests remain unexecuted because the required test-runner artifact could not be downloaded under the environment's network restriction. The final backend configuration edit also could not be recompiled because javac failed opening a cached dependency. Browser/API integration, Docker and responsive visual checks remain unverified.
