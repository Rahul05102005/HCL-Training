# JPA relationships review

## Existing model and changes

The model uses `ManyToOne` for role, organizer, tournament, team, venue, referee, and event references; `OneToOne` links a match to its fixture. These are the owning sides because the foreign keys live on those rows. `StandingEntity` now has a focused `OneToMany` collection for ordered form-result rows. No unnecessary bidirectional collection was added to users, teams, or tournaments.

References are lazy by default except `UserEntity.role`, which is read during authentication and authority construction. Read endpoints map DTOs within service transactions. Collection queries use entity graphs for required associations. Tournament and team player-count DTO data use grouped count queries instead of one count query per row. Tournament pulse uses count queries and bounded recent-match/announcement queries instead of loading every record.

The service layer now rejects cross-tournament fixture teams, teams not participating in a match, and players not belonging to the selected team before persistence.

## Important files

- `backend/src/main/java/com/sportx/backend/entity/`
- `backend/src/main/java/com/sportx/backend/repository/MatchRepository.java`
- `backend/src/main/java/com/sportx/backend/repository/StandingRepository.java`
- `backend/src/main/java/com/sportx/backend/service/MatchService.java`
- `backend/src/main/java/com/sportx/backend/service/TournamentPulseService.java`

## Verification and limits

Backend integration tests use H2 and verify service/API behavior. MySQL `ddl-auto: validate` could not be checked against the local database because credentials were rejected. Some tournament pulse standings are returned as a complete ranked table because the dashboard needs the leader and current table.
