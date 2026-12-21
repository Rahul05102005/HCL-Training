# Day 15 — Product Backlog

**Project:** SportX — Sports Tournament Management System

The backlog below carries forward the eight feature areas already listed in the Day 9 documentation and expanded in [user-stories.md](user-stories.md). The current repository contains no authoritative numbered FR1–FR8 Project Catalog; the FR references are provisional and must be confirmed against that catalog when available.

| ID | Functional Requirement | User Story | Priority | Story Points | Status |
| -- | ---------------------- | ---------- | -------- | ------------ | ------ |
| US-01 | FR1 — account registration and secure access (provisional mapping) | As a user, I want to register and sign in securely, so that I can access features permitted for my role. | High | 5 | Todo |
| US-02 | FR2 — tournament management (provisional mapping) | As an organizer, I want to create, view, and update tournament details, so that I can set up and maintain a competition. | High | 5 | Todo |
| US-03 | FR3 — team and player registration (provisional mapping) | As an organizer, I want to register teams and associate players with them, so that participants can be represented in a tournament. | High | 5 | Todo |
| US-04 | FR4 — match scheduling (provisional mapping) | As an organizer, I want to schedule matches with participating teams, dates, and venues, so that teams know when and where to compete. | High | 8 | Todo |
| US-05 | FR5 — live match scoring (provisional mapping) | As a referee, I want to record score updates during a match, so that the current match progress is available to viewers. | High | 8 | Todo |
| US-06 | FR6 — match finalization (provisional mapping) | As a referee, I want to finalize a completed match, so that its result becomes the official recorded result. | High | 5 | Todo |
| US-07 | FR7 — tournament standings (provisional mapping) | As a participant, I want to view standings for a tournament, so that I can understand team rankings and progress. | Medium | 5 | Todo |
| US-08 | FR8 — tournament dashboard (provisional mapping) | As an organizer, I want to see a dashboard summary of tournaments and match activity, so that I can monitor competition progress from one place. | Medium | 5 | Todo |

**Total planned estimate:** 46 story points.

## Status definitions

- **Todo** — captured in the backlog and not currently being worked.
- **In Progress** — work is underway.
- **Review** — work is awaiting review.
- **Done** — the applicable [Definition of Done](definition-of-done.md) is satisfied.

All stories are listed as **Todo** for this planning backlog. This does not certify implementation status for existing project features; update a story only after checking its actual work state and completion evidence.

## GitHub Projects board

**Board URL:** Not created. No GitHub Projects connector or GitHub CLI (`gh`) is available in this environment, so there is no verified board URL to record.

### Manual import steps

1. Open the existing HCL-Training repository on GitHub and inspect its **Projects** tab for an existing SportX board before creating anything.
2. Reuse a suitable existing board, or create one named **SportX — Day 15 Product Backlog** if none exists.
3. Configure the workflow statuses **Todo**, **In Progress**, **Review**, and **Done**.
4. Add one item for each US-01 through US-08 using the story description and acceptance criteria in [user-stories.md](user-stories.md).
5. Add **Priority**, **Story Points**, and **Status** fields; enter the values in the backlog table and start each item at Todo.
6. Copy the resulting board URL into this section after confirming all eight items and fields are present.

No duplicate issues or board were created from this environment.

## Sprint 4 follow-up from Day 36

| Priority | Item | Acceptance check |
|---|---|---|
| High | Automate MySQL and Postman verification | Fresh CI database migrates, restarts and passes the collection |
| High | Review self-service organizer and referee enrollment | Document approval rules and test allowed registrations |
| High | Coordinate refresh across browser tabs | Two tabs remain usable after simultaneous expiry |
| Medium | Measure tournament listing at scale | Record latency and explain the query plan with production-sized test data |
| Medium | Check simultaneous scoring | A stale write returns conflict without duplicating points |

See the [retrospective](../../../Daily_Tasks/day36/RETROSPECTIVE.md).
