package com.uxplima.kotl.application;

import java.time.InstantSource;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.kotl.domain.EndedReign;

public final class EndReign {

    private final ArenaSessions sessions;
    private final StatsLedger ledger;
    private final InstantSource clock;

    public EndReign(ArenaSessions sessions, StatsLedger ledger, InstantSource clock) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.ledger = Objects.requireNonNull(ledger, "ledger");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public Optional<EndedReign> run(UUID player) {
        Objects.requireNonNull(player, "player");
        return sessions.memberOf(player)
                .flatMap(member -> sessions.throneOf(member.arenaId())
                        .abdicateIfKing(player, clock.instant())
                        .map(ended -> {
                            ledger.recordReign(ended.king(), member.name(), ended.held());
                            return ended;
                        }));
    }
}
