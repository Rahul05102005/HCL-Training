# SportX – Smart Sports Tournament Management Platform
**HCL Java Full Stack Hackathon Master Capstone Project**

SportX is a comprehensive, production-quality sports tournament management platform designed specifically to demonstrate every technical competency outlined in the HCL assessment rubrics. The system covers Core Java 21 features, ACID database design, Spring Boot 3.3 REST architecture, JWT RBAC security with ownership validation, and a React + TypeScript frontend with Redux Toolkit and Tailwind CSS.

---

## 🏆 HCL Rubrics & Competency Coverage Matrix

| Area | Competencies Demonstrated | Implementation Location |
| :--- | :--- | :--- |
| **Core Java 21** | OOP, Inheritance, Sealed Classes, Records, Generics, Streams, Optionals, Modern Date/Time | [`core-java/src/main/java/com/sportx/core`](core-java/src/main/java/com/sportx/core) |
| **Database Design** | 3NF Normalization, Constraints, Foreign Keys, Triggers | [`database/schema.sql`](database/schema.sql) |
| **SQL Mastery** | Joins, Aggregation, HAVING, Subqueries, 10 Business Queries | [`database/queries.sql`](database/queries.sql) |
| **Performance & ACID** | Multi-table Transactions, Rollback demo, Indexes & EXPLAIN Plan | [`database/transactions.sql`](database/transactions.sql), [`database/EXPLAIN.md`](database/EXPLAIN.md) |
| **Spring Boot 3.3** | REST Controllers, JPA/Hibernate, `@Transactional`, Bean Validation | [`backend/src/main/java/com/sportx/backend`](backend/src/main/java/com/sportx/backend) |
| **Security & RBAC** | JWT Auth, Refresh Tokens, Role-Based Access Control, SpEL Ownership Checks | [`backend/src/main/java/com/sportx/backend/security`](backend/src/main/java/com/sportx/backend/security) |
| **React + TypeScript** | React 18, Redux Toolkit, React Router, React Hook Form, Zod, Tailwind CSS | [`frontend/src`](frontend/src) |
| **Live Pulse Engine** | Tournament Pulse dashboard, Live match score ticker, Standing points engine | [`frontend/src/pages/DashboardPage.tsx`](frontend/src/pages/DashboardPage.tsx) |

---

## 🚀 Quick Start Guide

### Prerequisites
- **JDK 21**
- **Apache Maven 3.9+**
- **MySQL 8.0.16+**
- **Node.js 20+ & npm 10+**

---

### 1. Start the complete application

Use the Windows startup helper after one-time MySQL account setup:

```powershell
.\start-sportx.bat
```

The helper loads private settings from `%LOCALAPPDATA%\SportX\sportx.env`, starts the MySQL service if needed, launches the Spring Boot API and React development server, and does not print database credentials. See [`START_SPORTX.md`](START_SPORTX.md) for setup and stop instructions. Flyway applies the schema migrations at backend startup; Hibernate validates entity mappings and does not create or modify tables. The development profile seeds BCrypt-hashed demo data after successful startup.

- **REST API Base URL**: `http://localhost:8080/api/v1`
- **Swagger UI / OpenAPI Documentation**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON Spec**: `http://localhost:8080/v3/api-docs`

See [`database/README.md`](database/README.md) for the MySQL schema, migration workflow, and existing-database safety notes. `.env.example` documents the expected keys; the startup helper reads the private local environment file.

---

Open `http://localhost:5173` in your browser after the startup helper launches the frontend.

---

## 🔑 Demo User Credentials

In `dev` and `test`, the backend seeds accounts with BCrypt-encoded passwords. For a fresh development database the shared demo password comes from `SPORTX_DEMO_PASSWORD`. Do not use these demo accounts in production. You can also use the **One-Click Role Demo Sign-in** buttons on the Login page:

| Role | Username | Password | Permissions |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `password123` | Full access across tournaments, teams, fixtures, and scores |
| **ORGANIZER** | `organizer1` | `password123` | Create tournaments, generate smart round-robin fixtures, manage teams |
| **REFEREE** | `referee1` | `password123` | Record live score events (goals, cards) and finalize matches |
| **PLAYER** | `player1` | `password123` | Register collegiate teams and view personal squad eligibility |

---

## 🏟️ Pre-Seeded Real-World Tournament Data

- **Tournament**: Tamil Nadu Inter-Engineering Super Cup 2026 (Football)
- **Format**: Round Robin with automatic standing points (Win: 3, Draw: 1, Loss: 0)
- **Participating Colleges & Teams**:
  - `BIT Thunderbolts` – Bannari Amman Institute of Technology, Sathyamangalam
  - `PSG Strikers` – PSG College of Technology, Coimbatore
  - `CIT Spartans` – Coimbatore Institute of Technology
  - `KEC Warriors` – Kongu Engineering College, Perundurai
- **Live Match**: PSG Strikers vs KEC Warriors (Currently in 72nd minute)
- **Completed Match**: BIT Thunderbolts 2 - 1 CIT Spartans (Standings updated)

---

## 🧪 Running Automated Test Suites

### 1. Core Java Unit Tests (JUnit 5)
```powershell
cd "c:\Users\prahu\OneDrive\Desktop\HCL-Training\Sports_tournament\core-java"
mvn -s ..\backend\.m2\settings-sportx.xml test
```
*Executes 9 unit tests verifying sealed classes, record calculations, generic repositories, squad size validations, and smart conflict detection.*

### 2. Spring Boot Integration Tests (MockMvc & JPA)
```powershell
cd "c:\Users\prahu\OneDrive\Desktop\HCL-Training\Sports_tournament\backend"
mvn -s .m2\settings-sportx.xml test
```
*Executes automated tests verifying JWT authentication, validation, exception handling, HTTP status codes, pagination/filtering, OpenAPI docs, and ACID match finalization.*

### 3. Frontend TypeScript & Production Build
```powershell
cd "c:\Users\prahu\OneDrive\Desktop\HCL-Training\Sports_tournament\frontend"
npm run build
```
*Validates type safety with `tsc` and generates minified production bundle in `dist/`.*

---

## 📁 Repository Structure

```
Sports tournament/
├── core-java/               # Pure Java 21 Domain Implementation
│   ├── src/main/java/com/sportx/core/
│   │   ├── domain/          # OOP hierarchy (Person, Player, Referee, Team, Fixture, etc.)
│   │   ├── model/           # Records & Sealed Classes (MatchResult, StandingRecord)
│   │   ├── repository/      # Generic Repository<T, ID> & InMemoryRepository
│   │   ├── service/         # SchedulingService (Smart conflict detection)
│   │   └── exceptions/      # Custom domain exceptions
│   └── src/test/java/       # JUnit 5 test suite
│
├── database/                # Relational Database Artifacts
│   ├── schema.sql           # 3NF DDL schema with constraints & foreign keys
│   ├── seed.sql             # Realistic Indian collegiate seed dataset (20+ rows per table)
│   ├── queries.sql          # 10 business analytical SQL queries
│   ├── view.sql             # tournament_summary_view definition
│   ├── indexes.sql          # Performance index definitions & justifications
│   ├── transactions.sql     # Multi-table ACID transaction & rollback demo
│   └── EXPLAIN.md           # Execution plan benchmarks & tradeoff analysis
│
├── backend/                 # Spring Boot 3.3.4 + Java 21 REST API
│   ├── src/main/java/com/sportx/backend/
│   │   ├── config/          # SecurityConfig, OpenApiConfig, DataSeeder
│   │   ├── security/        # JwtTokenProvider, JwtAuthFilter, SecurityEvaluator
│   │   ├── entity/          # 12 JPA entities (User, Tournament, Team, Match, etc.)
│   │   ├── repository/      # Spring Data JPA repositories with custom JPQL
│   │   ├── dto/             # Request/Response payloads with Bean Validation
│   │   ├── service/         # AuthService, TournamentService, MatchService, StandingService
│   │   ├── controller/      # Auth, Tournament, Team, Match, Standings REST endpoints
│   │   └── exception/       # GlobalExceptionHandler with RFC-compliant error schemas
│   └── src/test/java/       # MockMvc and Service test suites
│
└── frontend/                # React 18 + TypeScript + Tailwind CSS SPA
    ├── src/
    │   ├── api/             # Centralized Fetch API client with JWT refresh retry
    │   ├── store/           # Redux Toolkit store (authSlice, tournamentSlice, matchSlice)
    │   ├── components/      # Navbar, LiveTicker, ScoreModal, FinalizeModal, etc.
    │   ├── pages/           # DashboardPage, MatchesPage, StandingsPage, TeamsPage, Auth
    │   └── types/           # TypeScript interfaces matching backend models
    └── package.json         # React 18, Redux Toolkit, Lucide, Zod dependencies
```

## Days 31-38

Use [the exported contract](../Daily_Tasks/day31/sportx-openapi.json), [review guide](../Daily_Tasks/day36/DEMO-GUIDE.md) and [Postman instructions](../Daily_Tasks/day38/README.md). Flyway V4 adds version counters on tournaments and matches. V5 stores refresh grant digests. After upgrading, sign in again. The five-minute access token is renewed with a single-use refresh value. Logout revokes that value.

Admin role changes use PUT /api/v1/users/{id}/role and a JSON body such as {"role":"ROLE_TEAM_MANAGER"}. Existing PLAYER managers retain their own team rights. Public rosters omit private values. Only assigned referees, tournament owners with the organizer role and admins can submit scores.
