package com.uxplima.kotl.adapter.inbound.command;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.kotl.application.port.ArenaCatalog;
import com.uxplima.kotl.domain.ArenaDefinition;
import com.uxplima.uxmlib.command.annotation.SuggestionSource;

public final class ArenaSuggestions implements SuggestionSource {

    public static final String KEY = "kotl-arenas";

    private final ArenaCatalog catalog;

    public ArenaSuggestions(ArenaCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
    }

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (ArenaDefinition definition : catalog.definitions()) {
            if (definition.id().value().startsWith(typed)) {
                builder.suggest(definition.id().value());
            }
        }
        return builder.buildFuture();
    }
}
