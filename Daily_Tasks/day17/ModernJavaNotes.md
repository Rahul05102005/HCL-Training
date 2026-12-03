# Modern Java Notes (Java 9–21)

- **Records (Java 16):** Concise immutable data carriers. The compiler supplies a canonical constructor, accessors, `equals`, `hashCode`, and `toString`.
  `record Point(int x, int y) {}`; access with `point.x()`.
- **Compact constructors:** Validate or normalize record components without repeating the component list. Assigning the parameters is reflected in the generated fields.
  `record Age(int value) { Age { if (value < 0) throw new IllegalArgumentException(); } }`
- **Sealed types (Java 17):** `sealed interface Shape permits Circle, Rectangle {}` limits direct subtypes to the named permitted types. Each subtype must declare how it continues (`final`, `sealed`, or `non-sealed`).
- **Switch expressions (Java 14):** A switch can produce a value: `String label = switch (code) { case 1 -> "one"; default -> "other"; };`.
- **Pattern matching:** `if (value instanceof String text)` checks type and creates a scoped binding, avoiding a separate cast. Pattern matching for switch became final in Java 21 and can inspect permitted variants exhaustively.
- **Text blocks (Java 15):** Triple quotes preserve multiline text readably. `.formatted(...)` can fill placeholders.
- **`var` (Java 10):** Local variable type inference, only for initialized local variables. It is useful when the inferred type is clear; it does not make the variable dynamically typed.
- **Immutable collections (Java 9):** `List.of`, `Set.of`, and `Map.of` create unmodifiable collections. Structural changes such as `add` throw `UnsupportedOperationException`; elements themselves are not made deeply immutable.
- **String methods:** `strip()` removes Unicode-aware surrounding whitespace; `isBlank()` recognizes empty or whitespace-only strings; `lines()` gives a stream of lines; `repeat(n)` repeats the string.

The lab targets Java 21, so the pattern switch is standard language syntax. Earlier Java versions may require a simpler `instanceof`/if alternative; do not enable preview language features unless the build explicitly calls for them.
