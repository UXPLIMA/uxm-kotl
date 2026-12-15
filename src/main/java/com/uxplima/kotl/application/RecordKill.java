package com.uxplima.kotl.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.kotl.application.port.Rewards;
import com.uxplima.kotl.domain.ArenaId;
import com.uxplima.kotl.domain.EndedReign;

public final class RecordKill {

    public record Killer(UUID player, String name) {

        public Killer {
            Objects.requireNonNull(player, "player");
            Objects.requireNonNull(name, "name");
        }
    }

    public sealed interface Outcome permits Outcome.Counted, Outcome.NoKiller, Outcome.NotPlaying {

        record Counted(ArenaId arena, UUID killer, UUID victim, Optional<EndedReign> reign) implements Outcome {

            public Counted {
                Objects.requireNonNull(arena, "arena");
                Objects.requireNonNull(killer, "killer");
                Objects.requireNonNull(victim, "victim");
                Objects.requireNonNull(reign, "reign");
            }
        }

        record NoKiller(ArenaId arena, UUID victim, Optional<EndedReign> reign) implements Outcome {

            public NoKiller {
                Objects.requireNonNull(arena, "arena");
                Objects.requireNonNull(victim, "victim");
                Objects.requireNonNull(reign, "reign");
            }
        }

        record NotPlaying() implements Outcome {}
    }

    private final ArenaSessions sessions;
    private final StatsLedger ledger;
    private final Rewards rewards;
    private final EndReign endReign;

    public RecordKill(ArenaSessions sessions, StatsLedger ledger, Rewards rewards, EndReign endReign) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.ledger = Objects.requireNonNull(ledger, "ledger");
        this.rewards = Objects.requireNonNull(rewards, "rewards");
        this.endReign = Objects.requireNonNull(endReign, "endReign");
    }

    public Outcome run(UUID victim, Optional<Killer> killer) {
        Objects.requireNonNull(victim, "victim");
        Objects.requireNonNull(killer, "killer");

        ArenaSessions.Member member = sessions.memberOf(victim).orElse(null);
        if (member == null) {
            return new Outcome.NotPlaying();
        }

        Optional<EndedReign> ended = endReign.run(victim);
        Killer credited = killer.filter(candidate -> isRival(candidate, member)).orElse(null);
        if (credited == null) {
            return new Outcome.NoKiller(member.arenaId(), victim, ended);
        }

        ledger.recordKill(credited.player(), credited.name());
        rewards.forKill(credited.player(), credited.name());
        return new Outcome.Counted(member.arenaId(), credited.player(), victim, ended);
    }

    private boolean isRival(Killer candidate, ArenaSessions.Member victim) {
        if (candidate.player().equals(victim.player())) {
            return false;
        }
        return sessions.memberOf(candidate.player())
                .filter(member -> member.arenaId().equals(victim.arenaId()))
                .isPresent();
    }
}
