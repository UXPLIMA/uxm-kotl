package com.uxplima.kotl.adapter.outbound;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.uxplima.kotl.application.port.Rewards;
import com.uxplima.kotl.domain.MoneyGrant;
import com.uxplima.uxmlib.condition.action.NameFill;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.slf4j.Logger;

public final class ConfiguredRewards implements Rewards {

    @FunctionalInterface
    public interface Coins {

        boolean pay(UUID player, MoneyGrant grant);
    }

    @FunctionalInterface
    public interface Announcement {

        void paid(UUID player, MoneyGrant grant);
    }

    @FunctionalInterface
    public interface CommandSink {

        void dispatch(String command);
    }

    private final PluginSettings settings;
    private final Coins coins;
    private final CommandSink console;
    private final Scheduler scheduler;
    private final Announcement announcement;
    private final Logger logger;

    public ConfiguredRewards(
            PluginSettings settings,
            Coins coins,
            CommandSink console,
            Scheduler scheduler,
            Announcement announcement,
            Logger logger) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.coins = Objects.requireNonNull(coins, "coins");
        this.console = Objects.requireNonNull(console, "console");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.announcement = Objects.requireNonNull(announcement, "announcement");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public void forClaim(UUID player, String name) {
        pay(player, name, settings.current().rewards().claim());
    }

    @Override
    public void forKill(UUID player, String name) {
        pay(player, name, settings.current().rewards().kill());
    }

    private void pay(UUID player, String name, PluginSettings.Payout payout) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(name, "name");
        if (payout.isEmpty()) {
            return;
        }
        if (!payout.money().isEmpty()) {
            scheduler.async(() -> {
                for (MoneyGrant grant : payout.money()) {
                    if (coins.pay(player, grant)) {
                        announcement.paid(player, grant);
                    }
                }
            });
        }
        dispatch(name, payout.commands());
    }

    private void dispatch(String name, List<String> commands) {
        if (commands.isEmpty()) {
            return;
        }
        List<String> lines = new ArrayList<>(commands.size());
        for (String command : commands) {
            NameFill.into(command, name)
                    .ifPresentOrElse(
                            lines::add,
                            () -> logger.warn(
                                    "{} is not a name an account can have, so this reward command was skipped: {}",
                                    name,
                                    command));
        }
        scheduler.global(() -> lines.forEach(console::dispatch));
    }
}
