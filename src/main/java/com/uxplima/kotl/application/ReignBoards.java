package com.uxplima.kotl.application;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

import com.uxplima.kotl.domain.BoardKind;
import com.uxplima.uxmlib.board.Board;

public final class ReignBoards {

    @FunctionalInterface
    public interface Counter {
        void add(UUID player, Board board, long amount);
    }

    private final Counter counter;
    private final Consumer<UUID> eraser;

    public ReignBoards(Counter counter, Consumer<UUID> eraser) {
        this.counter = Objects.requireNonNull(counter, "counter");
        this.eraser = Objects.requireNonNull(eraser, "eraser");
    }

    public void reign(UUID player, Duration held) {
        Objects.requireNonNull(player, "player");
        long millis = Math.max(0, Objects.requireNonNull(held, "held").toMillis());
        if (millis > 0) {
            counter.add(player, BoardKind.HELD.board(), millis);
            counter.add(player, BoardKind.LONGEST.board(), millis);
        }
    }

    public void claim(UUID player) {
        counter.add(Objects.requireNonNull(player, "player"), BoardKind.CLAIMS.board(), 1);
    }

    public void kill(UUID player) {
        counter.add(Objects.requireNonNull(player, "player"), BoardKind.KILLS.board(), 1);
    }

    public void erase(UUID player) {
        eraser.accept(Objects.requireNonNull(player, "player"));
    }
}
