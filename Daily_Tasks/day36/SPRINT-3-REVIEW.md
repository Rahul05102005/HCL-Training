# Sprint 3 review

Scope: tournament lifecycle, API contract, concurrency and ownership. Review evidence in Day 35 and the verification report.

**Why use a graph?** Fetch the two to-one references with the page. A separate grouped query counts teams without multiplying page rows.

**Why can delete fail?** Existing teams, fixtures or standings require their parent. A 409 lets the caller resolve dependencies without losing history.
