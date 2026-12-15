package com.uxplima.kotl.adapter.inbound.command;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import org.bukkit.Server;
import org.bukkit.World;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.uxmlib.command.annotation.SuggestionSource;

public final class WorldSuggestions implements SuggestionSource {

    public static final String KEY = "kotl-worlds";

    private final Server server;

    public WorldSuggestions(Server server) {
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (World world : server.getWorlds()) {
            if (world.getName().toLowerCase(Locale.ROOT).startsWith(typed)) {
                builder.suggest(world.getName());
            }
        }
        return builder.buildFuture();
    }
}
