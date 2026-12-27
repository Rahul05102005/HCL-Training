# Code coverage

## JaCoCo

JaCoCo instruments the test run and records which application instructions were executed. Maven creates its HTML report at `target/site/jacoco/index.html` during `verify`; the machine-readable report is `target/site/jacoco/jacoco.xml`.

## Metrics

- **Instruction coverage** counts executed Java bytecode instructions.
- **Line coverage** counts source lines with at least one executed instruction.
- **Branch coverage** measures executed outcomes of conditional decisions.
- **Method coverage** counts methods that were entered by tests.
- **Class coverage** counts classes with at least one executed method.

## Actual results

The successful `mvn clean verify` run on 2026-12-27 produced these totals:

| Metric | Covered / total | Coverage |
| --- | ---: | ---: |
| Instructions | 245 / 268 | 91.4% |
| Lines | 55 / 62 | 88.7% |
| Branches | 14 / 16 | 87.5% |
| Methods | 27 / 31 | 87.1% |
| Classes | 10 / 10 | 100.0% |

The generated HTML report is at `target/site/jacoco/index.html`; a captured copy is at `reports/jacoco/index.html`. `reports/coverage-summary.txt` records the same totals.

## What coverage tells us

Coverage helps find code that the current tests never executed, so a developer can consider adding useful tests. It does not prove that assertions are strong, requirements are correct, all input combinations were tested, or that the software has no bugs. High coverage alone is not a quality guarantee; tests must also check meaningful expected behavior.
