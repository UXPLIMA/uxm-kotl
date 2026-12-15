package com.uxplima.kotl.adapter.inbound.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.bukkit.entity.Player;

import com.uxplima.kotl.adapter.outbound.PluginSettings;
import com.uxplima.kotl.application.ReadStats;
import com.uxplima.kotl.domain.PlayerStats;
import com.uxplima.uxmlib.menu.binding.MenuBindings;

public final class LeaderboardMenu {

    public static final String MENU = "top";

    public record Row(int rank, PlayerStats stats) {

        public Row {
            Objects.requireNonNull(stats, "stats");
            if (rank < 1) {
                throw new IllegalArgumentException("a rank is counted from one, got: " + rank);
            }
        }
    }

    private final Windows windows;
    private final ReadStats readStats;
    private final PluginSettings settings;

    public LeaderboardMenu(MenuBindings bindings, Windows windows, ReadStats readStats, PluginSettings settings) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.readStats = Objects.requireNonNull(readStats, "readStats");
        this.settings = Objects.requireNonNull(settings, "settings");

        Objects.requireNonNull(bindings, "bindings");
        bindings.list("kotl:top", context -> rows());
        bindings.condition("kotl:nobody-yet", (context, args) -> rows().isEmpty());
        bindings.placeholder(
                "rank", context -> Integer.toString(context.entry(Row.class).rank()));
        bindings.placeholder(
                "place", context -> Integer.toString(context.entry(Row.class).rank()));
    }

    public void open(Player player) {
        Objects.requireNonNull(player, "player");
        windows.open(player, MENU, null);
    }

    private List<Row> rows() {
        List<PlayerStats> best = readStats.top(settings.current().menus().topSize());
        List<Row> rows = new ArrayList<>(best.size());
        for (int index = 0; index < best.size(); index++) {
            rows.add(new Row(index + 1, best.get(index)));
        }
        return List.copyOf(rows);
    }
}
