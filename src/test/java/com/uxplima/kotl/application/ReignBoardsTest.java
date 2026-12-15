package com.uxplima.kotl.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.uxplima.kotl.adapter.outbound.KotlBoardText;
import com.uxplima.kotl.domain.BoardKind;
import com.uxplima.uxmlib.board.Board;
import org.junit.jupiter.api.Test;

class ReignBoardsTest {

    private static final UUID ALEX = UUID.randomUUID();

    @Test
    void eachFactReachesItsBoards() {
        List<String> added = new ArrayList<>();
        List<UUID> erased = new ArrayList<>();
        ReignBoards boards =
                new ReignBoards((player, board, amount) -> added.add(board.word() + "=" + amount), erased::add);

        boards.reign(ALEX, Duration.ofSeconds(90));
        boards.reign(ALEX, Duration.ZERO);
        boards.claim(ALEX);
        boards.kill(ALEX);
        boards.erase(ALEX);

        assertThat(added).containsExactly("held=90000", "longest=90000", "claims=1", "kills=1");
        assertThat(erased).containsExactly(ALEX);
    }

    @Test
    void theLongestReignIsARecordAndTimeIsShownAsTime() {
        assertThat(BoardKind.LONGEST.board().kind()).isEqualTo(Board.Kind.RECORD);
        assertThat(BoardKind.HELD.board().kind()).isEqualTo(Board.Kind.COUNTER);
        KotlBoardText text = new KotlBoardText((key, reader, values) -> key.name());

        assertThat(text.score(BoardKind.KILLS.board(), 7, null)).isEqualTo("7");
        assertThat(text.score(BoardKind.HELD.board(), 90_000, null)).isNotEqualTo("90000");
    }
}
