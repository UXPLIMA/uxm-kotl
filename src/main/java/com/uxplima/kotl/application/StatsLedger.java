package com.uxplima.kotl.application;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.kotl.application.port.PlayerStatsRepository;
import com.uxplima.kotl.domain.PlayerStats;

public final class StatsLedger {

    private final PlayerStatsRepository repository;
    private final ReignBoards boards;

    public StatsLedger(PlayerStatsRepository repository, ReignBoards boards) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.boards = Objects.requireNonNull(boards, "boards");
    }

    public PlayerStats recordReign(UUID player, String name, Duration held) {
        Objects.requireNonNull(held, "held");
        PlayerStats written = write(current(player, name).plusReign(held));
        boards.reign(player, held);
        return written;
    }

    public PlayerStats recordClaim(UUID player, String name) {
        PlayerStats written = write(current(player, name).plusClaim());
        boards.claim(player);
        return written;
    }

    public PlayerStats recordKill(UUID player, String name) {
        PlayerStats written = write(current(player, name).plusKill());
        boards.kill(player);
        return written;
    }

    public void erase(UUID player) {
        Objects.requireNonNull(player, "player");
        repository.erase(player);
        boards.erase(player);
    }

    public Optional<PlayerStats> named(String name) {
        return repository.named(Objects.requireNonNull(name, "name"));
    }

    public PlayerStats current(UUID player, String name) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(name, "name");
        PlayerStats stored = repository.find(player).orElse(null);
        if (stored == null) {
            return PlayerStats.empty(player, name);
        }
        return name.isBlank() ? stored : stored.withName(name);
    }

    private PlayerStats write(PlayerStats stats) {
        repository.save(stats);
        return stats;
    }
}
