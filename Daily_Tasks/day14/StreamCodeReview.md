# Stream Code Review

## Potential external mutation
No pipeline adds to an external collection or changes shared business state. Report results are produced with collectors, immutable `toList()` results, or primitive reductions.

## Changes made
Day 14 creates new result collections through `collect`, `toList`, `groupingBy`, `partitioningBy`, and `toMap`. Numeric summaries use `summarizingDouble`, `summingDouble`, and `reduce`. The performance pipeline maps each order to a local numeric result and sums the results.

## Remaining side effects
The explicitly labeled `peek` prints one selected order ID for debugging. Console output is its sole purpose; it does not alter the stream data or external collections. `forEach` prints the already computed category report. These actions are sequential display operations, not pipeline state mutation.
