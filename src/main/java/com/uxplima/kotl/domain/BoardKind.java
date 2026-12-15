package com.uxplima.kotl.domain;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.uxmlib.board.Board;

public enum BoardKind {
    HELD("held", true),
    LONGEST("longest", true),
    CLAIMS("claims", false),
    KILLS("kills", false);

    private final String word;
    private final boolean time;

    BoardKind(String word, boolean time) {
        this.word = word;
        this.time = time;
    }

    public Board board() {
        return switch (this) {
            case HELD -> Boards.HELD;
            case LONGEST -> Boards.LONGEST;
            case CLAIMS -> Boards.CLAIMS;
            case KILLS -> Boards.KILLS;
        };
    }

    public String word() {
        return word;
    }

    public boolean isTime() {
        return time;
    }

    public static Optional<BoardKind> byWord(String word) {
        Objects.requireNonNull(word, "word");
        return Arrays.stream(values()).filter(kind -> kind.word.equals(word)).findFirst();
    }

    private static final class Boards {

        static final Board HELD = Board.counter("held");
        static final Board LONGEST = Board.record("longest");
        static final Board CLAIMS = Board.counter("claims");
        static final Board KILLS = Board.counter("kills");

        private Boards() {}
    }
}
