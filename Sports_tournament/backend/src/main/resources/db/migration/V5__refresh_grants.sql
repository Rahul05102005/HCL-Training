CREATE TABLE refresh_grants (
    digest VARCHAR(64) PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    expires_at BIGINT NOT NULL
);
CREATE INDEX ix_refresh_expiry ON refresh_grants(expires_at);
