# Shape and Invoice Review

`Shape` is a sealed interface permitting exactly `Circle`, `Rectangle`, and `Triangle`. Each permitted implementation is a record, giving it immutable components and generated value methods. Compact constructors reject zero or negative dimensions.

An exhaustive Java 21 pattern switch calculates circle area as πr², rectangle area as length × width, and triangle area as base × height / 2. The compiler can check that every permitted shape is handled.

The invoice uses a text block with customer greeting, invoice identifier, amount due, and payment information. `ModernJavaLab` output includes areas 12.57, 12.00, and 5.00 for the sample shapes, confirms invalid radius rejection, and prints the invoice. See `TestResults.md` for actual executed checks.
