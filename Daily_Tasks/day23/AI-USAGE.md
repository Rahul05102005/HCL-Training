# AI usage for Day 23

Codex helped draft and review the examples. The initial suggestions are illustrative. GitHub Copilot was not used to generate them. The earlier [Day 11 AI log](../day11/AI-USAGE.md) records that exercise separately.

## Java review

| Requirement | Illustrative draft | Problem | Correction and verification |
| --- | --- | --- | --- |
| Add amounts within each order status | `groupingBy(Order::status, counting())` | The collector counts rows. | Replaced it with `summingLong(Order::amountCents)`. Java returned the expected 43000, 2000, and 50000 cents for the three statuses. |
| Rank up to three customers by delivered spending | Mutate a shared HashMap in `parallelStream().forEach()`, then limit before sorting. | Writes can race, ineligible orders are counted, and the limit cuts candidates too early. | Filtered deliveries, collected totals by ID, and sorted before limiting. Java returned IDs 101, 102, and 103 in the expected order. |

## SQL review

| Requirement | Illustrative draft | Problem | Correction and verification |
| --- | --- | --- | --- |
| Count delivered orders for every customer | Inner join directly to order lines and count order IDs. | Multi-line orders inflate counts and missing matches disappear. | Aggregated one row per order and used left joins. MySQL returned counts of 2 for customer 101 and 0 for customer 108. |
| Find categories with average delivered line value above 120.00 | Use `WHERE AVG(i.unit_price_at_sale) >= 120`. | The aggregate is unavailable in WHERE, unit price ignores quantity, and equality should fail. | Used HAVING with the average of quantity times sale price. MySQL returned only Electronics at 570.00. |

## SportX review

The following examples apply the same checks to existing SportX reporting. Its Java module uses in-memory repositories, and the SQL examples use the proposed Day 19 relational design. The day23 exercise keeps these examples separate from the application.

### Java 1. Stable top scorers

The existing `TournamentService.getTopScorers` returns up to ten players ranked by goals. The illustrative draft uses `stats.stream().limit(10).sorted(Comparator.comparingInt(PlayerStatRecord::goals).reversed()).toList()`. It can discard a higher scorer early and makes ties depend on input order.

```java
var ranked = stats.stream()
        .sorted(Comparator.comparingInt(PlayerStatRecord::goals).reversed()
                .thenComparing(PlayerStatRecord::playerId))
        .limit(10)
        .toList();
```

Using SportX's `PlayerStatRecord`, the expected order for input 9 (2 goals), 4 (2 goals), and 3 (3 goals) was 3, 4, 9. The standalone check returned that order.

### Java 2. Count completed matches

The analytics report already recognizes that both teams record a played match. The illustrative draft `standings.stream().mapToLong(Standing::getPlayed).sum()` would count one match twice and halve the scoring average. Retain the existing divide-by-two rule for complete standings and protect the zero-match case.

```java
long matches = standings.stream().mapToLong(Standing::getPlayed).sum() / 2;
long goals = standings.stream().mapToLong(Standing::getGoalsFor).sum();
double rate = matches == 0 ? 0.0 : (double) goals / matches;
```

Two standing rows for a single 3–0 result should show one completed match and 3.0 goals per match. The standalone check used the SportX domain types.

### SQL 1. Count teams and players in a participation report

The Day 20 participation report needs one count for teams and another for players. An illustrative draft uses `COUNT(tm.team_id)` after joining teams to players. A team with two players appears twice. Count distinct teams, as the existing report does.

```sql
SELECT COUNT(DISTINCT tm.team_id) AS teams, COUNT(p.person_id) AS players
FROM team AS tm
LEFT JOIN player AS p ON p.team_id = tm.team_id
WHERE tm.tournament_id = 1 AND tm.team_id IN (1, 2);
```

With one extra player on team 1 in a rolled-back test, MySQL returned the expected two teams and three players.

### SQL 2. Keep scheduled fixtures in the match summary

The Day 21 match summary includes fixtures that are awaiting results. An illustrative draft uses `JOIN match_record AS m ON m.fixture_id = f.fixture_id`, which removes fixtures that have yet to produce a match row. Keep the existing left join.

```sql
SELECT f.fixture_id, m.status AS match_status
FROM fixture AS f
LEFT JOIN match_record AS m ON m.fixture_id = f.fixture_id
WHERE f.tournament_id = 1 ORDER BY f.fixture_id;
```

MySQL returned fixture 1 as COMPLETED and the temporary scheduled fixture 23001 with NULL match status. The temporary fixture was rolled back.
