# Optional Refactoring Review

## Findings

The reviewed tournament code already uses Optional consistently for applicable ID lookups. No existing source changes were needed or made for this Day 15 task.

| Original class or method | Previous return behavior | Updated Optional behavior | Caller handling | Verification |
|---|---|---|---|---|
| `Repository.findById(ID)` | Existing contract returns `Optional<T>` | Already `Optional<T>` | Service uses the lookup contract | Source inspection; project compilation recorded in `TestResults.md` |
| `InMemoryRepository.findById(Long)` | Existing ID lookup | Returns `Optional.ofNullable(storage.get(id))`; null IDs return `Optional.empty()` | Callers receive an Optional | Source inspection; project compilation recorded in `TestResults.md` |
| `TournamentService.findTournamentById(Long)` | Existing service lookup | Already returns the repository's `Optional<Tournament>` | Caller may handle an absent tournament | Source inspection; project compilation recorded in `TestResults.md` |
| Required tournament, team, and match lookups in `TournamentService` | Missing entity is an error for these operations | Existing calls use `orElseThrow(() -> new EntityNotFoundException(...))` | Business operations fail with the existing meaningful exception | Source inspection; project compilation recorded in `TestResults.md` |

No `null` return was found for an applicable find-by-ID method in the reviewed Sports Tournament Java sources. The subscription demo independently shows an Optional lookup and `SubscriptionNotFoundException` for a missing required subscription.
