package com.uxplima.kotl.adapter.inbound.command;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.kotl.domain.ArenaDefinition.Piece;
import com.uxplima.uxmlib.command.annotation.SuggestionSource;

public final class PieceSuggestions implements SuggestionSource {

    public static final String KEY = "kotl-pieces";

    private static final List<String> PIECES = List.of(
            "corner1",
            "corner2",
            "plate",
            "spawn",
            "exit",
            "world",
            "name",
            "join-on-enter",
            "clear-inventory",
            "clear-effects",
            "mode");

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (String piece : PIECES) {
            if (piece.startsWith(typed)) {
                builder.suggest(piece);
            }
        }
        return builder.buildFuture();
    }

    public static boolean isPiece(String written) {
        return Piece.of(written).isPresent();
    }
}
