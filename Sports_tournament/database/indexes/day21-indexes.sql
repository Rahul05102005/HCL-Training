-- SportX Day 21: exactly two additional indexes for existing query patterns.
-- Run once after schema.sql. These do not replace the six existing indexes.
USE sportx_db;

-- Approved roster lookup used by TeamRepository.findApprovedTeamsByTournamentId.
CREATE INDEX idx_teams_tournament_registration
    ON teams (tournament_id, registration_status);

-- Recent announcements lookup used by
-- AnnouncementRepository.findByTournamentIdOrderByCreatedAtDesc.
CREATE INDEX idx_announcements_tournament_created
    ON announcements (tournament_id, created_at);
