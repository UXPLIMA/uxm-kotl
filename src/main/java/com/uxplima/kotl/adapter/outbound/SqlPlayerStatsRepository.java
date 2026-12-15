package com.uxplima.kotl.adapter.outbound;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.uxplima.kotl.application.port.PlayerStatsRepository;
import com.uxplima.kotl.domain.PlayerStats;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StatementBinder;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import org.slf4j.Logger;

public final class SqlPlayerStatsRepository implements PlayerStatsRepository {

    private final String table;
    private final String selectAllSql;
    private static final List<String> COLUMNS =
            List.of("player_id", "name", "held_ms", "longest_ms", "claims", "kills");

    private final Database database;
    private final Scheduler scheduler;
    private final Logger logger;
    private final Map<UUID, PlayerStats> rows = new ConcurrentHashMap<>();
    private final String selectOneSql;
    private final String deleteOneSql;
    private final DataSynchronizer sync;

    static final String CHANNEL = "uxmkotl:stats";

    public SqlPlayerStatsRepository(
            Database database, String table, Scheduler scheduler, Logger logger, DataSynchronizer sync) {
        this.table = Objects.requireNonNull(table, "table");
        this.selectAllSql = "SELECT player_id, name, held_ms, longest_ms, claims, kills FROM " + table;
        this.selectOneSql = selectAllSql + " WHERE player_id = ?";
        this.deleteOneSql = "DELETE FROM " + table + " WHERE player_id = ?";
        this.database = Objects.requireNonNull(database, "database");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.sync = Objects.requireNonNull(sync, "sync");
        sync.subscribe(CHANNEL, this::heard);
    }

    public void loadAll() {
        List<PlayerStats> stored = database.transaction(
                sql -> sql.query(selectAllSql, statement -> {}, SqlPlayerStatsRepository::toStats));
        stored.forEach(stats -> rows.put(stats.player(), stats));
    }

    @Override
    public Optional<PlayerStats> find(UUID player) {
        Objects.requireNonNull(player, "player");
        return Optional.ofNullable(rows.get(player));
    }

    @Override
    public void save(PlayerStats stats) {
        Objects.requireNonNull(stats, "stats");
        rows.put(stats.player(), stats);
        scheduler.async(() -> write(stats));
    }

    @Override
    public void erase(UUID player) {
        Objects.requireNonNull(player, "player");
        database.inTransaction(sql -> sql.update(deleteOneSql, statement -> statement.setString(1, player.toString())));
        rows.remove(player);
        tell(player);
    }

    @Override
    public Optional<PlayerStats> named(String name) {
        Objects.requireNonNull(name, "name");
        return rows.values().stream()
                .filter(stats -> stats.name().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public List<PlayerStats> top(int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("a leaderboard needs at least one row, got: " + limit);
        }
        return rows.values().stream()
                .sorted(Comparator.comparing(PlayerStats::totalHeld)
                        .reversed()
                        .thenComparing(stats -> stats.player().toString()))
                .limit(limit)
                .toList();
    }

    private void write(PlayerStats stats) {
        String upsert = database.dialect().upsert(table, "player_id", COLUMNS);
        StatementBinder binder = statement -> {
            statement.setString(1, stats.player().toString());
            statement.setString(2, stats.name());
            statement.setLong(3, stats.totalHeld().toMillis());
            statement.setLong(4, stats.longestReign().toMillis());
            statement.setInt(5, stats.claims());
            statement.setInt(6, stats.kills());
        };
        try {
            database.inTransaction(sql -> sql.update(upsert, binder));
        } catch (RuntimeException writeFailed) {
            logger.warn("Cannot store the stats of {}", stats.player(), writeFailed);
            return;
        }
        tell(stats.player());
    }

    private void tell(UUID player) {
        try {
            sync.publish(CHANNEL, player.toString());
        } catch (RuntimeException notTold) {
            logger.warn("Cannot tell the network that the stats of {} changed", player, notTold);
        }
    }

    private void heard(String message) {
        UUID player = UUID.fromString(message);
        database.transaction(sql -> sql.queryFirst(
                        selectOneSql,
                        statement -> statement.setString(1, player.toString()),
                        SqlPlayerStatsRepository::toStats))
                .ifPresentOrElse(fresh -> rows.put(player, fresh), () -> rows.remove(player));
    }

    private static PlayerStats toStats(ResultSet row) throws SQLException {
        return new PlayerStats(
                UUID.fromString(row.getString("player_id")),
                row.getString("name"),
                Duration.ofMillis(row.getLong("held_ms")),
                Duration.ofMillis(row.getLong("longest_ms")),
                row.getInt("claims"),
                row.getInt("kills"));
    }
}
