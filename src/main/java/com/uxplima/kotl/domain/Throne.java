package com.uxplima.kotl.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class Throne {

    public sealed interface Outcome permits Outcome.Claimed, Outcome.AlreadyKing, Outcome.OnCooldown {

        record Claimed(UUID king, Optional<EndedReign> previous) implements Outcome {

            public Claimed {
                Objects.requireNonNull(king, "king");
                Objects.requireNonNull(previous, "previous");
            }
        }

        record AlreadyKing(UUID king) implements Outcome {

            public AlreadyKing {
                Objects.requireNonNull(king, "king");
            }
        }

        record OnCooldown(UUID king, Duration remaining) implements Outcome {

            public OnCooldown {
                Objects.requireNonNull(king, "king");
                Objects.requireNonNull(remaining, "remaining");
            }
        }
    }

    private Crown crown = Crown.vacant();

    public Crown crown() {
        return crown;
    }

    public Duration reignAt(Instant now) {
        Objects.requireNonNull(now, "now");
        return crown instanceof Crown.Held held ? held.reign().durationAt(now) : Duration.ZERO;
    }

    public Outcome claim(UUID player, Instant now, Duration cooldown) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(now, "now");
        Objects.requireNonNull(cooldown, "cooldown");
        if (cooldown.isNegative()) {
            throw new IllegalArgumentException("a claim cooldown cannot be negative, got: " + cooldown);
        }

        if (crown instanceof Crown.Held held) {
            Reign reign = held.reign();
            if (reign.king().equals(player)) {
                return new Outcome.AlreadyKing(player);
            }
            Instant protectedUntil = reign.startedAt().plus(cooldown);
            if (now.isBefore(protectedUntil)) {
                return new Outcome.OnCooldown(reign.king(), Duration.between(now, protectedUntil));
            }
        }

        Optional<EndedReign> previous = end(now);
        crown = new Crown.Held(new Reign(player, now));
        return new Outcome.Claimed(player, previous);
    }

    public Optional<EndedReign> abdicate(Instant now) {
        Objects.requireNonNull(now, "now");
        return end(now);
    }

    public Optional<EndedReign> abdicateIfKing(UUID player, Instant now) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(now, "now");
        if (crown instanceof Crown.Held held && held.reign().king().equals(player)) {
            return end(now);
        }
        return Optional.empty();
    }

    private Optional<EndedReign> end(Instant now) {
        if (!(crown instanceof Crown.Held held)) {
            return Optional.empty();
        }
        crown = Crown.vacant();
        return Optional.of(new EndedReign(held.reign().king(), held.reign().durationAt(now)));
    }
}
