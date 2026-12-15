package com.uxplima.kotl.adapter.outbound;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.uxplima.kotl.application.message.Keys;
import com.uxplima.kotl.domain.BoardKind;
import com.uxplima.uxmlib.board.Board;
import com.uxplima.uxmlib.board.BoardText;
import com.uxplima.uxmlib.common.Durations;
import org.jspecify.annotations.Nullable;

public final class KotlBoardText implements BoardText {

    @FunctionalInterface
    public interface Words {
        String of(Keys key, @Nullable UUID reader, Map<String, String> values);
    }

    private final Words words;

    public KotlBoardText(Words words) {
        this.words = Objects.requireNonNull(words, "words");
    }

    @Override
    public String nobody(@Nullable UUID reader) {
        return words.of(Keys.PLACEHOLDER_NOBODY, reader, Map.of());
    }

    @Override
    public String none(@Nullable UUID reader) {
        return words.of(Keys.PLACEHOLDER_NONE, reader, Map.of());
    }

    @Override
    public String resets(@Nullable UUID reader, Left left) {
        return switch (left) {
            case Left.Days days ->
                words.of(
                        Keys.PLACEHOLDER_RESETS_DAYS,
                        reader,
                        Map.of("days", String.valueOf(days.days()), "hours", String.valueOf(days.hours())));
            case Left.Hours hours ->
                words.of(
                        Keys.PLACEHOLDER_RESETS_HOURS,
                        reader,
                        Map.of("hours", String.valueOf(hours.hours()), "minutes", String.valueOf(hours.minutes())));
            case Left.Minutes minutes ->
                words.of(Keys.PLACEHOLDER_RESETS_MINUTES, reader, Map.of("minutes", String.valueOf(minutes.minutes())));
        };
    }

    @Override
    public String score(Board board, long score, @Nullable UUID reader) {
        boolean time = BoardKind.byWord(board.word()).map(BoardKind::isTime).orElse(false);
        return time ? Durations.format(Duration.ofMillis(score)) : Long.toString(score);
    }
}
