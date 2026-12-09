# Indexing

InnoDB B-tree indexes keep keys in order, which helps MySQL find a value or scan a range without reading every row. The city index is a single-column example for customer lookups. The orders index combines status and date, so MySQL can look up one status and scan the dates inside it in order. It also supports a status-only lookup through the leftmost column. A date-only lookup generally needs a different index if that query matters enough.

A unique index also prevents duplicate keys. Day 20's existing unique indexes on customer email and product SKU already cover those lookups, so Day 21 reuses them.

In SportX, `(referee_id, scheduled_time)` helps list an individual referee's fixtures in time order. `(sport_id, start_date)` helps find tournaments for one sport within a date range. The existing tournament fixture schedule index already handles schedules by tournament.

Read `EXPLAIN` by comparing the access type, chosen key, estimated rows, and Extra column. An index can be available while MySQL still prefers a table scan. The estimates describe the plan, and the small seed dataset is useful for comparing access paths. It is too small to draw conclusions about elapsed time.

Add an index for a lookup, join, or sort you expect to run often. Check for an existing index with the same leading columns first. Each extra index uses storage and adds work when rows are inserted, updated, or deleted.
