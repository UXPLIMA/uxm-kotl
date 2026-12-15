package com.uxplima.kotl.application.port;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.kotl.domain.PlayerStats;

public interface PlayerStatsRepository {

    Optional<PlayerStats> find(UUID player);

    void save(PlayerStats stats);

    void erase(UUID player);

    Optional<PlayerStats> named(String name);

    List<PlayerStats> top(int limit);
}
