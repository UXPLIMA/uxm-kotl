package com.uxplima.kotl.domain;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

public record EndedReign(UUID king, Duration held) {

    public EndedReign {
        Objects.requireNonNull(king, "king");
        Objects.requireNonNull(held, "held");
        if (held.isNegative()) {
            throw new IllegalArgumentException("a reign cannot last a negative time, got: " + held);
        }
    }
}
