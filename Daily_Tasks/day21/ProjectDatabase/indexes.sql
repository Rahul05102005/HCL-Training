USE day19_sportx;

-- Find a referee's assignments in scheduled order.
CREATE INDEX ix_fixture_referee_schedule ON fixture (referee_id, scheduled_time);

-- Browse upcoming tournaments for a selected sport.
CREATE INDEX ix_tournament_sport_start ON tournament (sport_id, start_date);
