-- One row per player who has ever taken the crown or knocked somebody off. A player who has done neither
-- has no row: the empty record costs no storage and no write.
--
-- name        the last name the player was seen under, so a leaderboard can be drawn without asking the
--             server about a player who is offline
-- held_ms     every reign added together
-- longest_ms  the longest single reign
CREATE TABLE IF NOT EXISTS {prefix}stats (
    player_id  VARCHAR(36) NOT NULL,
    name       VARCHAR(32) NOT NULL,
    held_ms    BIGINT      NOT NULL,
    longest_ms BIGINT      NOT NULL,
    claims     INTEGER     NOT NULL,
    kills      INTEGER     NOT NULL,
    PRIMARY KEY (player_id)
);
