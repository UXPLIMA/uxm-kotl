package com.uxplima.kotl.application;

import java.time.Duration;
import java.time.InstantSource;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.kotl.application.port.Rewards;
import com.uxplima.kotl.domain.ArenaId;
import com.uxplima.kotl.domain.EndedReign;
import com.uxplima.kotl.domain.Throne;

public final class ClaimCrown {

    public sealed interface Outcome permits Outcome.Crowned, Outcome.AlreadyKing, Outcome.Blocked, Outcome.NotPlaying {

        record Crowned(ArenaId arena, UUID king, Optional<EndedReign> previous) implements Outcome {

            public Crowned {
                Objects.requireNonNull(arena, "arena");
                Objects.requireNonNull(king, "king");
                Objects.requireNonNull(previous, "previous");
            }
        }

        record AlreadyKing(UUID king) implements Outcome {

            public AlreadyKing {
                Objects.requireNonNull(king, "king");
            }
        }

        record Blocked(UUID king, Duration remaining) implements Outcome {

            public Blocked {
                Objects.requireNonNull(king, "king");
                Objects.requireNonNull(remaining, "remaining");
            }
        }

        record NotPlaying() implements Outcome {}
    }

    private final ArenaSessions sessions;
    private final StatsLedger ledger;
    private final Rewards rewards;
    private final InstantSource clock;

    public ClaimCrown(ArenaSessions sessions, StatsLedger ledger, Rewards rewards, InstantSource clock) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.ledger = Objects.requireNonNull(ledger, "ledger");
        this.rewards = Objects.requireNonNull(rewards, "rewards");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public Outcome run(UUID player, Duration cooldown) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(cooldown, "cooldown");

        ArenaSessions.Member member = sessions.memberOf(player).orElse(null);
        if (member == null) {
            return new Outcome.NotPlaying();
        }

        Throne.Outcome outcome = sessions.throneOf(member.arenaId()).claim(player, clock.instant(), cooldown);
        return switch (outcome) {
            case Throne.Outcome.AlreadyKing kept -> new Outcome.AlreadyKing(kept.king());
            case Throne.Outcome.OnCooldown blocked -> new Outcome.Blocked(blocked.king(), blocked.remaining());
            case Throne.Outcome.Claimed claimed -> crowned(member, claimed);
        };
    }

    private Outcome crowned(ArenaSessions.Member member, Throne.Outcome.Claimed claimed) {
        claimed.previous().ifPresent(this::bank);
        ledger.recordClaim(member.player(), member.name());
        rewards.forClaim(member.player(), member.name());
        return new Outcome.Crowned(member.arenaId(), member.player(), claimed.previous());
    }

    private void bank(EndedReign ended) {
        String name =
                sessions.memberOf(ended.king()).map(ArenaSessions.Member::name).orElse("");
        ledger.recordReign(ended.king(), name, ended.held());
    }
}
