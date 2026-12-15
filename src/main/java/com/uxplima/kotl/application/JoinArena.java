package com.uxplima.kotl.application;

import java.util.Objects;
import java.util.UUID;

import com.uxplima.kotl.application.port.ArenaCatalog;
import com.uxplima.kotl.application.port.ArenaGateway;
import com.uxplima.kotl.domain.Arena;
import com.uxplima.kotl.domain.ArenaId;

public final class JoinArena {

    public sealed interface Outcome
            permits Outcome.Joined, Outcome.UnknownArena, Outcome.Disabled, Outcome.AlreadyPlaying {

        record Joined(Arena arena) implements Outcome {

            public Joined {
                Objects.requireNonNull(arena, "arena");
            }
        }

        record UnknownArena(String requested) implements Outcome {

            public UnknownArena {
                Objects.requireNonNull(requested, "requested");
            }
        }

        record Disabled(Arena arena) implements Outcome {

            public Disabled {
                Objects.requireNonNull(arena, "arena");
            }
        }

        record AlreadyPlaying(ArenaId arena) implements Outcome {

            public AlreadyPlaying {
                Objects.requireNonNull(arena, "arena");
            }
        }
    }

    private final ArenaCatalog catalog;
    private final ArenaSessions sessions;
    private final ArenaGateway gateway;

    public JoinArena(ArenaCatalog catalog, ArenaSessions sessions, ArenaGateway gateway) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.gateway = Objects.requireNonNull(gateway, "gateway");
    }

    public Outcome run(UUID player, String name, String requested) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(requested, "requested");

        return sessions.memberOf(player)
                .<Outcome>map(member -> new Outcome.AlreadyPlaying(member.arenaId()))
                .orElseGet(() -> admit(player, name, requested));
    }

    private Outcome admit(UUID player, String name, String requested) {
        if (!ArenaId.isValid(requested)) {
            return new Outcome.UnknownArena(requested);
        }
        Arena arena = catalog.byId(new ArenaId(requested)).orElse(null);
        if (arena == null) {
            return new Outcome.UnknownArena(requested);
        }
        if (!arena.enabled()) {
            return new Outcome.Disabled(arena);
        }
        sessions.enter(player, name, arena);
        gateway.admit(player, arena, true);
        return new Outcome.Joined(arena);
    }

    public Outcome enter(UUID player, String name, Arena arena) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(arena, "arena");

        if (sessions.isPlaying(player)) {
            return new Outcome.AlreadyPlaying(
                    sessions.memberOf(player).orElseThrow().arenaId());
        }
        if (!arena.enabled()) {
            return new Outcome.Disabled(arena);
        }
        sessions.enter(player, name, arena);
        gateway.admit(player, arena, false);
        return new Outcome.Joined(arena);
    }
}
