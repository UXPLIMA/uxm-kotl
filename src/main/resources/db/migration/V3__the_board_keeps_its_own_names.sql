-- The board reads names from a table of its own, the shape every UXM plugin's board shares.
--
-- The name a player joined under is written there when they are let in. The names the stats
-- table already holds are copied over, so a player who is away keeps their name on the board.
CREATE TABLE IF NOT EXISTS {prefix}name (
    player_id VARCHAR(36) NOT NULL,
    name      VARCHAR(32) NOT NULL,
    PRIMARY KEY (player_id)
);

INSERT INTO {prefix}name (player_id, name)
    SELECT player_id, name FROM {prefix}stats WHERE name <> '';
