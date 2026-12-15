package com.uxplima.kotl.application;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.uxplima.kotl.application.port.PlayerStatsRepository;
import com.uxplima.kotl.domain.PlayerStats;

public final class ReadStats {

    public static final int MAXIMUM_TOP = 100;

    private final PlayerStatsRepository repository;

    public ReadStats(PlayerStatsRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository");
    }

    public PlayerStats of(UUID player, String name) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(name, "name");
        return repository.find(player).orElseGet(() -> PlayerStats.empty(player, name));
    }

    public List<PlayerStats> top(int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("a leaderboard needs at least one row, got: " + limit);
        }
        return repository.top(Math.min(limit, MAXIMUM_TOP));
    }
}
