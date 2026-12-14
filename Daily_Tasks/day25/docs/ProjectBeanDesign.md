# SportX bean design

The actual backend Maven project is `com.sportx:sportx-backend` with Spring Boot 3.3.4 and Java 21. Its packages separate controllers, services, repositories, entities, configuration, and security. The separate Core Java module has its own in-memory domain and scoring implementations.

| Existing bean | Responsibility | Actual dependencies | Injection |
| --- | --- | --- | --- |
| `TournamentController`, `MatchController`, `TeamController`, `StandingsController`, `CatalogController` | Receive HTTP requests and delegate | TournamentService, MatchService, TeamService, StandingService, or SportVenueService, respectively | Lombok-generated constructors |
| `TournamentService` | Tournament and fixture workflow | Tournament, sport, user, team, fixture, match, venue and announcement repositories, plus StandingService and MatchService | Lombok-generated constructor |
| `MatchService` | Fixture scheduling, match state and scoring | Match, fixture, tournament, team, venue, user, player and score event repositories, plus StandingService | Lombok-generated constructor |
| `TeamService` | Team registration and player roster | TeamRepository, PlayerRepository, TournamentRepository, UserRepository | Lombok-generated constructor |
| `StandingService` | Calculate and retrieve standings | StandingRepository | Lombok-generated constructor |
| `SportVenueService` | Sports and venue catalog | SportRepository, VenueRepository | Lombok-generated constructor |
| Spring Data repositories | Persist and query entities such as TournamentEntity, PlayerEntity, FixtureEntity, and MatchEntity | Spring Data and configured JPA infrastructure | Spring creates proxies and injects them into service constructors |

The service layer uses `@Service`. The repository interfaces extend Spring Data JPA repositories, with `@Repository` marking persistence interfaces in this project. Entities represent persisted rows and are managed by JPA. Player operations belong to TeamService, and referee assignments use MatchService with users from UserRepository. There is no separate backend PlayerService or RefereeService to wire in.

Existing examples of `@Component` include the JWT authentication filter and the development data seeder. `SecurityConfig` and `OpenApiConfig` already use `@Configuration` and `@Bean` for explicitly constructed infrastructure. These are good places to keep construction logic that requires framework or third-party settings.

The Core Java module defines `ScoringRule` and implements it with `FootballScoringRule`, `BasketballScoringRule`, and `CricketScoringRule`. `ScoringRuleFactory` currently selects a rule by sport code. If the backend later adopts those strategies, configuration methods can register the existing classes as beans. A fixed consumer can use `@Qualifier`; a match service whose sport varies by request would instead inject a registry keyed by sport code.

The backend's final dependency fields and `@RequiredArgsConstructor` already make dependencies explicit. Tests can construct a service with fake or mock repositories. This review did not change or run the backend.
