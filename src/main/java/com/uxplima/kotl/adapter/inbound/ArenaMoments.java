package com.uxplima.kotl.adapter.inbound;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiConsumer;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.kotl.application.ArenaSessions;
import com.uxplima.kotl.domain.ArenaId;
import com.uxplima.uxmlib.condition.ItemStore;
import com.uxplima.uxmlib.condition.Wallet;
import com.uxplima.uxmlib.condition.action.ActionContext;
import com.uxplima.uxmlib.condition.action.ActionCostException;
import com.uxplima.uxmlib.condition.action.ActionList;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;

public final class ArenaMoments {

    private static final String KEY_MARK = "@";

    private static final String BROADCAST = "[broadcast]";

    private final Server server;
    private final Scheduler scheduler;
    private final ArenaSessions sessions;
    private final Messages messages;
    private final Wallet wallet;
    private final Styler styler;

    public ArenaMoments(
            Server server,
            Scheduler scheduler,
            ArenaSessions sessions,
            Messages messages,
            Wallet wallet,
            Styler styler) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.wallet = Objects.requireNonNull(wallet, "wallet");
        this.styler = Objects.requireNonNull(styler, "styler");
    }

    public void fire(Player player, ArenaId arena, List<String> lines, TagResolver... values) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(arena, "arena");
        run(player, roomIn(arena), lines, values);
    }

    public void fire(Player player, List<Player> room, List<String> lines, TagResolver... values) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(room, "room");
        run(player, List.copyOf(room), lines, values);
    }

    public void fire(Player player, List<String> lines, TagResolver... values) {
        Objects.requireNonNull(player, "player");
        run(player, List.of(player), lines, values);
    }

    public void fire(UUID player, List<String> lines, TagResolver... values) {
        Objects.requireNonNull(player, "player");
        Player target = server.getPlayer(player);
        if (target != null) {
            run(target, List.of(target), lines, values);
        }
    }

    private void run(Player player, List<Player> room, List<String> lines, TagResolver... values) {
        Objects.requireNonNull(lines, "lines");
        Objects.requireNonNull(values, "values");
        if (lines.isEmpty()) {
            return;
        }
        ActionContext together = contextFor(player, Audience.audience(room), player, values);
        for (String line : lines) {
            if (namesAKey(line) && reachesTheRoom(line)) {
                for (Player viewer : room) {
                    runOne(line, contextFor(player, viewer, viewer, values));
                }
                continue;
            }
            runOne(line, together);
        }
    }

    private static boolean namesAKey(String line) {
        int close = line.indexOf(']');
        return close >= 0 && line.substring(close + 1).strip().startsWith(KEY_MARK);
    }

    private static boolean reachesTheRoom(String line) {
        int close = line.indexOf(']');
        return close >= 0 && line.substring(0, close + 1).strip().equals(BROADCAST);
    }

    private void runOne(String line, ActionContext context) {
        try {
            ActionList.parse(List.of(line)).run(context);
        } catch (IllegalArgumentException unreadable) {
            server.getLogger()
                    .warning("This line of an effects list cannot be read, so it did nothing: " + line + " ("
                            + unreadable.getMessage() + ")");
        } catch (ActionCostException unaffordable) {
            server.getLogger()
                    .fine("This line of an effects list asked for a cost the player could not pay: " + line + " ("
                            + unaffordable.getMessage() + ")");
        }
    }

    private List<Player> roomIn(ArenaId arena) {
        return sessions.playersIn(arena).stream()
                .map(member -> server.getPlayer(member.player()))
                .filter(Objects::nonNull)
                .toList();
    }

    private ActionContext contextFor(Player player, Audience room, Player reader, TagResolver... values) {
        return ActionContext.builder(Operands.standard())
                .style(line -> styler.tokens(line, messages.localeOf(reader)))
                .words(path ->
                        MiniMessage.miniMessage().serialize(messages.render(reader, MessageKey.of(path, path), values)))
                .perReader(
                        (each, path) -> MiniMessage.miniMessage()
                                .serialize(messages.render(each, MessageKey.of(path, path), values)),
                        (each, line) -> styler.tokens(line, messages.localeOf(each)))
                .player(player)
                .itemStore(ItemStore.inventory())
                .wallet(wallet)
                .broadcast(room)
                .consoleSink(line -> scheduler.global(() -> server.dispatchCommand(server.getConsoleSender(), line)))
                .barShown((shownTo, shownBar) -> {})
                .playerSink(line -> server.dispatchCommand(player, line))
                .later(takesTheBarDown(player))
                .build();
    }

    private BiConsumer<Duration, Runnable> takesTheBarDown(Player subject) {
        return (delay, what) -> scheduler.entityLater(subject, delay, what);
    }
}
