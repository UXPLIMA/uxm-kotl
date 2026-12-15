package com.uxplima.kotl.domain;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

public record PlayerStats(UUID player, String name, Duration totalHeld, Duration longestReign, int claims, int kills) {

    public PlayerStats {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(totalHeld, "totalHeld");
        Objects.requireNonNull(longestReign, "longestReign");
        requireNotNegative("totalHeld", totalHeld);
        requireNotNegative("longestReign", longestReign);
        if (claims < 0) {
            throw new IllegalArgumentException("claims must not be negative, got: " + claims);
        }
        if (kills < 0) {
            throw new IllegalArgumentException("kills must not be negative, got: " + kills);
        }
    }

    public static PlayerStats empty(UUID player, String name) {
        return new PlayerStats(player, name, Duration.ZERO, Duration.ZERO, 0, 0);
    }

    public PlayerStats plusReign(Duration held) {
        Objects.requireNonNull(held, "held");
        requireNotNegative("held", held);
        Duration longest = held.compareTo(longestReign) > 0 ? held : longestReign;
        return new PlayerStats(player, name, totalHeld.plus(held), longest, claims, kills);
    }

    public PlayerStats plusClaim() {
        return new PlayerStats(player, name, totalHeld, longestReign, claims + 1, kills);
    }

    public PlayerStats plusKill() {
        return new PlayerStats(player, name, totalHeld, longestReign, claims, kills + 1);
    }

    public PlayerStats withName(String newName) {
        Objects.requireNonNull(newName, "newName");
        return new PlayerStats(player, newName, totalHeld, longestReign, claims, kills);
    }

    private static void requireNotNegative(String field, Duration value) {
        if (value.isNegative()) {
            throw new IllegalArgumentException(field + " must not be negative, got: " + value);
        }
    }
}
