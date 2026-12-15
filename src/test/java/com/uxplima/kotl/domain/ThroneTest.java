package com.uxplima.kotl.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class ThroneTest {

    private static final Instant T0 = Instant.parse("2030-01-01T12:00:00Z");
    private static final Duration PROTECTION = Duration.ofSeconds(5);

    private final UUID alex = UUID.randomUUID();
    private final UUID sam = UUID.randomUUID();
    private final Throne throne = new Throne();

    @Test
    void theFirstClaimTakesAnEmptyThrone() {
        assertThat(throne.claim(alex, T0, PROTECTION)).isEqualTo(new Throne.Outcome.Claimed(alex, Optional.empty()));
        assertThat(throne.crown().king()).contains(alex);
    }

    @Test
    void aNewKingIsProtectedForTheCooldown() {
        throne.claim(alex, T0, PROTECTION);

        assertThat(throne.claim(sam, T0.plusSeconds(3), PROTECTION))
                .isEqualTo(new Throne.Outcome.OnCooldown(alex, Duration.ofSeconds(2)));
        assertThat(throne.crown().king()).contains(alex);
    }

    @Test
    void afterTheCooldownTheCrownChangesHandsAndTheOldReignIsBanked() {
        throne.claim(alex, T0, PROTECTION);

        Throne.Outcome taken = throne.claim(sam, T0.plusSeconds(5), PROTECTION);

        assertThat(taken)
                .isEqualTo(new Throne.Outcome.Claimed(sam, Optional.of(new EndedReign(alex, Duration.ofSeconds(5)))));
        assertThat(throne.reignAt(T0.plusSeconds(8))).isEqualTo(Duration.ofSeconds(3));
    }

    @Test
    void theKingCannotClaimAgain() {
        throne.claim(alex, T0, PROTECTION);

        assertThat(throne.claim(alex, T0.plusSeconds(60), PROTECTION)).isEqualTo(new Throne.Outcome.AlreadyKing(alex));
    }

    @Test
    void onlyTheKingCanAbdicateAndAVacantThroneEndsNothing() {
        throne.claim(alex, T0, PROTECTION);

        assertThat(throne.abdicateIfKing(sam, T0.plusSeconds(10))).isEmpty();
        assertThat(throne.abdicateIfKing(alex, T0.plusSeconds(10)))
                .contains(new EndedReign(alex, Duration.ofSeconds(10)));
        assertThat(throne.crown()).isEqualTo(Crown.vacant());
        assertThat(throne.abdicate(T0.plusSeconds(11))).isEmpty();
        assertThat(throne.reignAt(T0.plusSeconds(11))).isZero();
    }

    @Test
    void aNegativeCooldownIsRefused() {
        assertThatThrownBy(() -> throne.claim(alex, T0, Duration.ofSeconds(-1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void statsAddReignsAndKeepTheLongest() {
        PlayerStats stats = PlayerStats.empty(alex, "Alex")
                .plusClaim()
                .plusReign(Duration.ofSeconds(30))
                .plusClaim()
                .plusReign(Duration.ofSeconds(10))
                .plusKill();

        assertThat(stats)
                .isEqualTo(new PlayerStats(alex, "Alex", Duration.ofSeconds(40), Duration.ofSeconds(30), 2, 1));
    }

    @Test
    void aCuboidIsBuiltFromAnyTwoCornersAndIncludesItsEdges() {
        Cuboid hill = Cuboid.of(new BlockPos(10, 70, -5), new BlockPos(0, 64, 5));

        assertThat(hill).isEqualTo(new Cuboid(0, 64, -5, 10, 70, 5));
        assertThat(hill.contains(10, 70, 5)).isTrue();
        assertThat(hill.contains(11, 70, 5)).isFalse();
        assertThat(hill.floorCentre()).isEqualTo(new BlockPos(5, 64, 0));
        assertThatThrownBy(() -> new Cuboid(5, 0, 0, 0, 0, 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
