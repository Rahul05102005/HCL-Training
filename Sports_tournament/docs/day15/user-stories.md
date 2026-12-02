# Day 15 — User Stories

**Project:** SportX — Sports Tournament Management System

## Requirement source and traceability

The SportX README, Day 9 backlog, Day 13 stories, and project source were reviewed. This checkout does not contain a Project Catalog or authoritative descriptions numbered FR1–FR8. Earlier training notes also record that the official FR definitions were unavailable. To avoid inventing requirements, the FR labels below are **provisional working references** that map in order to the eight existing Day 9 feature areas. They are not represented as verified catalog wording. Replace or confirm these references when the official catalog is available; the stories preserve existing scope from the project documentation.

The README identifies ADMIN, ORGANIZER, REFEREE, and PLAYER roles. A general user/participant can view tournament information. Stories use those roles only where they fit the documented feature.

## US-01 — Account registration and secure access

**Related requirement:** FR1 — provisional reference to Day 9 “User Registration and Login”; authoritative FR1 wording was not found.

**User story:** As a user, I want to register and sign in securely, so that I can access features permitted for my role.

**Acceptance criteria:**
- A user can register with valid required details.
- A user with valid credentials can sign in; invalid credentials receive an appropriate error.
- Protected actions follow the user's assigned role.
- Invalid or incomplete registration details are rejected with useful feedback.

**Story points:** 5 (Fibonacci) — registration, sign-in, validation, and role-aware access.

**Priority:** High — access is foundational to role-specific workflows.

## US-02 — Tournament management

**Related requirement:** FR2 — provisional reference to Day 9 “Tournament Management”; authoritative FR2 wording was not found.

**User story:** As an organizer, I want to create, view, and update tournament details, so that I can set up and maintain a competition.

**Acceptance criteria:**
- An authorized organizer can create a tournament with its required details.
- Required fields and invalid values are validated with useful feedback.
- Saved tournament details can be viewed and updated by an authorized user.
- Users without permission cannot perform organizer-only changes.

**Story points:** 5 (Fibonacci) — tournament data, persistence, validation, and authorization.

**Priority:** High — tournament setup enables the competition workflow.

## US-03 — Team and player registration

**Related requirement:** FR3 — provisional reference to Day 9 “Team Management”; authoritative FR3 wording was not found.

**User story:** As an organizer, I want to register teams and associate players with them, so that participants can be represented in a tournament.

**Acceptance criteria:**
- A team can be registered with its required details.
- Players can be associated with the appropriate team.
- Missing, invalid, or duplicate registration data is rejected with a clear explanation.
- Saved team and player information can be reviewed.

**Story points:** 5 (Fibonacci) — linked team/player data and registration rules.

**Priority:** High — teams and players are needed for tournament participation.

## US-04 — Match scheduling

**Related requirement:** FR4 — provisional reference to Day 9 “Match Scheduling”; authoritative FR4 wording was not found.

**User story:** As an organizer, I want to schedule matches with participating teams, dates, and venues, so that teams know when and where to compete.

**Acceptance criteria:**
- An authorized organizer can schedule a match for a tournament.
- Selected teams, date/time, and venue are recorded and displayed.
- Invalid scheduling details and conflicts are detected and explained.
- A match cannot be scheduled with invalid or ineligible teams.

**Story points:** 8 (Fibonacci) — scheduling coordinates teams, venue, time, and conflict rules.

**Priority:** High — scheduled fixtures are needed to run matches.

## US-05 — Live match scoring

**Related requirement:** FR5 — provisional reference to Day 9 “Live Match Scoring”; authoritative FR5 wording was not found.

**User story:** As a referee, I want to record score updates during a match, so that the current match progress is available to viewers.

**Acceptance criteria:**
- An authorized referee can record a score update for the correct active match.
- The displayed match score reflects accepted updates.
- Invalid updates and updates from unauthorized users are rejected with a clear message.
- Updates remain associated with the correct match.

**Story points:** 8 (Fibonacci) — match state, referee authorization, scoring rules, and timely updates.

**Priority:** High — scoring records live match progress.

## US-06 — Match finalization

**Related requirement:** FR6 — provisional reference to Day 9 “Match Finalization”; authoritative FR6 wording was not found.

**User story:** As a referee, I want to finalize a completed match, so that its result becomes the official recorded result.

**Acceptance criteria:**
- An authorized referee can finalize a match eligible for completion.
- The final result is saved and can be retrieved afterward.
- Unauthorized users and invalid finalization attempts receive a clear rejection.
- Repeating finalization does not silently create a conflicting result.

**Story points:** 5 (Fibonacci) — bounded workflow with result persistence and authorization safeguards.

**Priority:** High — finalized results feed tournament records.

## US-07 — Tournament standings

**Related requirement:** FR7 — provisional reference to Day 9 “Tournament Standings”; authoritative FR7 wording was not found.

**User story:** As a participant, I want to view standings for a tournament, so that I can understand team rankings and progress.

**Acceptance criteria:**
- A user can view standings for a selected tournament.
- Standings reflect recorded match results and the configured ranking rules.
- Teams are shown in rank order with relevant points or totals.
- An unavailable or unknown tournament is handled with a clear message.

**Story points:** 5 (Fibonacci) — apply ranking rules and present ordered standings.

**Priority:** Medium — standings provide progress visibility from recorded results.

## US-08 — Tournament dashboard

**Related requirement:** FR8 — provisional reference to Day 9 “Tournament Dashboard”; authoritative FR8 wording was not found.

**User story:** As an organizer, I want to see a dashboard summary of tournaments and match activity, so that I can monitor competition progress from one place.

**Acceptance criteria:**
- The dashboard presents relevant tournament and match summaries.
- Summary information is readable and corresponds to available project data.
- Empty or unavailable data is handled clearly.
- Dashboard information is refreshed according to the application's supported behavior.

**Story points:** 5 (Fibonacci) — aggregate tournament and match activity with empty-data handling.

**Priority:** Medium — summarizes activity for organizer oversight.

## Planning note

These estimates and priorities are planning values based on existing project documentation. This backlog does not claim that each feature is complete or that a GitHub Projects board exists. Feature status is recorded separately in [product-backlog.md](product-backlog.md).
