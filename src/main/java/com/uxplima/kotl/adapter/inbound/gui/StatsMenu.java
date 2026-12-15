package com.uxplima.kotl.adapter.inbound.gui;

import java.util.Objects;

import org.bukkit.entity.Player;

import com.uxplima.kotl.adapter.inbound.ArenaChat;
import com.uxplima.kotl.application.ReadStats;
import com.uxplima.kotl.domain.PlayerStats;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuContext;

public final class StatsMenu {

    public static final String MENU = "stats";

    private final Windows windows;
    private final ReadStats readStats;

    public StatsMenu(MenuBindings bindings, Windows windows, ReadStats readStats, ArenaChat chat) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.readStats = Objects.requireNonNull(readStats, "readStats");

        Objects.requireNonNull(bindings, "bindings");
        Objects.requireNonNull(chat, "chat");
        bindings.placeholder("player", context -> of(context).name());
        bindings.placeholder("held", context -> chat.time(of(context).totalHeld()));
        bindings.placeholder("longest", context -> chat.time(of(context).longestReign()));
        bindings.placeholder("claims", context -> Integer.toString(of(context).claims()));
        bindings.placeholder("kills", context -> Integer.toString(of(context).kills()));
    }

    public void open(Player player) {
        Objects.requireNonNull(player, "player");
        windows.open(player, MENU, readStats.of(player.getUniqueId(), player.getName()));
    }

    private static PlayerStats of(MenuContext context) {
        Object entry = context.entry().orElse(null);
        if (entry instanceof LeaderboardMenu.Row row) {
            return row.stats();
        }
        return context.subject(PlayerStats.class);
    }
}
