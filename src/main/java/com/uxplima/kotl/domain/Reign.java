package com.uxplima.kotl.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Reign(UUID king, Instant startedAt) {

    public Reign {
        Objects.requireNonNull(king, "king");
        Objects.requireNonNull(startedAt, "startedAt");
    }

    public Duration durationAt(Instant now) {
        Objects.requireNonNull(now, "now");
        Duration held = Duration.between(startedAt, now);
        return held.isNegative() ? Duration.ZERO : held;
    }
}
