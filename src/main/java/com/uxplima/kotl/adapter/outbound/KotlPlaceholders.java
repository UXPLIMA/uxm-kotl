package com.uxplima.kotl.adapter.outbound;

import java.time.InstantSource;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.OfflinePlayer;

import com.uxplima.kotl.application.ArenaSessions;
import com.uxplima.kotl.application.ReadStats;
import com.uxplima.kotl.domain.ArenaId;
import com.uxplima.kotl.domain.PlayerStats;
import com.uxplima.uxmlib.board.BoardAnswers;
import com.uxplima.uxmlib.board.BoardText;
import com.uxplima.uxmlib.common.Durations;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderProvider;
import org.jspecify.annotations.Nullable;

public final class KotlPlaceholders implements PlaceholderProvider {

    public static final String IDENTIFIER = "uxmkotl";

    private static final String NOTHING = "";
    private static final String KING_PREFIX = "king_";
    private static final String REIGN_PREFIX = "reign_";
    private final ArenaSessions sessions;
    private final ReadStats readStats;
    private final InstantSource clock;
    private final BoardAnswers boards;
    private final BoardText words;

    public KotlPlaceholders(
            ArenaSessions sessions, ReadStats readStats, InstantSource clock, BoardAnswers boards, BoardText words) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.readStats = Objects.requireNonNull(readStats, "readStats");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.boards = Objects.requireNonNull(boards, "boards");
        this.words = Objects.requireNonNull(words, "words");
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, String parameter) {
        String request = parameter.toLowerCase(Locale.ROOT);
        if (request.startsWith(KING_PREFIX)) {
            return kingOf(request.substring(KING_PREFIX.length()), player);
        }
        if (request.startsWith(REIGN_PREFIX)) {
            return reignOf(request.substring(REIGN_PREFIX.length()));
        }
        if (boards.handles(request)) {
            return player == null
                    ? boards.answer(null, null, request)
                    : boards.answer(player.getUniqueId(), player.getName(), request);
        }
        if (player == null) {
            return NOTHING;
        }
        return ofPlayer(player.getUniqueId(), request);
    }

    private @Nullable String ofPlayer(UUID player, String request) {
        return switch (request) {
            case "arena" ->
                sessions.memberOf(player)
                        .map(member -> member.arenaId().value())
                        .orElse(NOTHING);
            case "reign" -> ownReign(player);
            case "held" -> Durations.format(statsOf(player).totalHeld());
            case "longest" -> Durations.format(statsOf(player).longestReign());
            case "claims" -> String.valueOf(statsOf(player).claims());
            case "kills" -> String.valueOf(statsOf(player).kills());
            default -> null;
        };
    }

    private String kingOf(String arena, @Nullable OfflinePlayer viewer) {
        return arenaId(arena)
                .map(id -> sessions.kingOf(id)
                        .flatMap(sessions::memberOf)
                        .map(ArenaSessions.Member::name)
                        .orElseGet(() -> words.nobody(viewer == null ? null : viewer.getUniqueId())))
                .orElse(NOTHING);
    }

    private String reignOf(String arena) {
        return arenaId(arena)
                .map(id -> sessions.throneOf(id).reignAt(clock.instant()))
                .filter(held -> !held.isZero())
                .map(Durations::format)
                .orElse(NOTHING);
    }

    private String ownReign(UUID player) {
        return sessions.memberOf(player)
                .filter(member ->
                        sessions.kingOf(member.arenaId()).filter(player::equals).isPresent())
                .map(member ->
                        Durations.format(sessions.throneOf(member.arenaId()).reignAt(clock.instant())))
                .orElse(NOTHING);
    }

    private PlayerStats statsOf(UUID player) {
        return readStats.of(player, NOTHING);
    }

    private static Optional<ArenaId> arenaId(String raw) {
        return ArenaId.isValid(raw) ? Optional.of(new ArenaId(raw)) : Optional.empty();
    }
}
