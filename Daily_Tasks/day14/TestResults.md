# Day 14 Test Results

Command used from the repository root: create `Daily_Tasks/day14/compile-check`, then run `javac -encoding UTF-8 -d Daily_Tasks/day14/compile-check Daily_Tasks/day14/src/main/java/streams/SalesAnalytics.java` followed by `java -cp Daily_Tasks/day14/compile-check streams.SalesAnalytics`.

| Test case | Expected result | Actual result | Status |
|---|---|---|---|
| Sample order count | Exactly 1,000 | 1,000 | PASS |
| Revenue by category | Sum of each item's quantity × unit price grouped by category | Books $24,954.14; Electronics $18,035.25; Home $45,828.30; Sports $26,045.83 | PASS |
| Top three customers | Descending revenue, ties alphabetically | Neha $22,088.42; Tara $17,849.42; Vikram $14,655.77 | PASS |
| Status partition | Completed and non-completed groups account for all orders | 334 completed; 666 non-completed | PASS |
| Average basket size | Average total item quantity per order | 3.33 units/order | PASS |
| Joined products | Distinct product names, comma separated | Coffee Maker, Desk Lamp, Headphones, Java Guide, Keyboard, SQL Handbook, Water Bottle, Yoga Mat | PASS |
| Total order count | 1,000 | 1,000 | PASS |
| `anyMatch` status check | A cancelled order exists | true | PASS |
| Highest-value order | Maximum order revenue | ORD-0043, $412.25 | PASS |
| Filtering and mapping | Completed orders containing Books and mapped labels | 167 orders; labels begin `ORD-0001:Asha`, `ORD-0002:Dev`, `ORD-0003:Neha` | PASS |
| `flatMap` | Flatten nested order lines | 8 distinct products; sample list sorted and limited to 5 | PASS |
| Collectors and terminal operations | Demonstrated collectors and operations produce values | `toList`, `toSet`, `groupingBy`, `partitioningBy`, `toMap`, `joining`, `summarizingDouble`, `summingDouble`, `reduce`, `forEach`, `count`, match checks, `findFirst`, `max` all executed | PASS |
| Sequential/parallel result equality | Same CPU-heavy mapping result | true | PASS |
| Sequential/parallel timing | Average of 3 measured runs after warm-up | Sequential 33.773 ms; parallel 5.078 ms (this run only) | PASS |
| Day 14 compile and run | Java 21 compile and successful application run | Successful compile and run using `Daily_Tasks/day14/compile-check` | PASS |
| Existing tournament report behavior | Relevant project tests pass | Production sources compiled with javac. Maven could not create local repository at `C:\.m2\repository` (Access denied), so Maven tests did not run | BLOCKED |
| External mutation review | No external collection mutation in pipelines | None found; debug output is read-only console output | PASS |

Timing depends on processor load, JVM state, and available cores. The reported measurement does not establish that parallel execution is always faster.
