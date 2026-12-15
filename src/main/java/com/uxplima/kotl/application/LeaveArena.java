package com.uxplima.kotl.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.kotl.application.port.ArenaGateway;
import com.uxplima.kotl.domain.Arena;
import com.uxplima.kotl.domain.EndedReign;

public final class LeaveArena {

    public enum Exit {
        TO_EXIT,

        IN_PLACE,

        GONE
    }

    public sealed interface Outcome permits Outcome.Left, Outcome.NotPlaying {

        record Left(Arena arena, Optional<EndedReign> reign) implements Outcome {

            public Left {
                Objects.requireNonNull(arena, "arena");
                Objects.requireNonNull(reign, "reign");
            }
        }

        record NotPlaying() implements Outcome {}
    }

    private final ArenaSessions sessions;
    private final ArenaGateway gateway;
    private final EndReign endReign;

    public LeaveArena(ArenaSessions sessions, ArenaGateway gateway, EndReign endReign) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.gateway = Objects.requireNonNull(gateway, "gateway");
        this.endReign = Objects.requireNonNull(endReign, "endReign");
    }

    public Outcome run(UUID player, Exit exit) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(exit, "exit");
        if (!sessions.isPlaying(player)) {
            return new Outcome.NotPlaying();
        }

        Optional<EndedReign> ended = endReign.run(player);
        ArenaSessions.Member member = sessions.exit(player).orElseThrow();

        if (exit != Exit.GONE) {
            gateway.release(player, member.arena(), exit == Exit.TO_EXIT);
        }
        return new Outcome.Left(member.arena(), ended);
    }
}
