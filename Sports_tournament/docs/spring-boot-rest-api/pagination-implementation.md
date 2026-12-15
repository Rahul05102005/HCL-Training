# Pagination, sorting, and filtering

## Implemented lists

Spring Data `Pageable` is used for tournament (optional compatibility mode), team, player roster, tournament-match, live-match, and score-event lists. Defaults are zero-based page 0 and size 20 (the UI may request smaller pages); sizes above 100 and unsupported sort keys return 400. Sort keys are allowlisted per resource. Tournament lists also support status and name/sport search.

Successful paginated responses keep an array under `ApiResponse.data` and return `X-Total-Elements`, legacy `X-Total-Count`, `X-Page`, `X-Page-Size`, `X-Total-Pages`, `X-Has-Next`, and `X-Has-Previous`. Tournament queries stay unpaged when no paging/sort parameter is supplied for legacy consumers.

`TeamsPage` and `MatchesPage` send page/size/sort and use the response headers for page controls. The frontend uses the existing Axios client and Vite `/api` proxy.

## Scope and limits

There is no user-list endpoint, so no user pagination API was added. Sports and venue catalogs are small lookup lists; standings are a tournament-sized ranking required by the dashboard. Those remain unpaged. The aggregate pulse limits match/announcement cards and counts total matches in the database.

## Important files and tests

- `backend/src/main/java/com/sportx/backend/util/PaginationSupport.java`
- `backend/src/main/java/com/sportx/backend/controller/{Tournament,Team,Match}Controller.java`
- `frontend/src/components/PaginationControls.tsx`
- `frontend/src/pages/{TeamsPage,MatchesPage}.tsx`
- `backend/src/test/java/com/sportx/backend/TournamentControllerTest.java`
- Frontend verification: `npm.cmd run build`.
