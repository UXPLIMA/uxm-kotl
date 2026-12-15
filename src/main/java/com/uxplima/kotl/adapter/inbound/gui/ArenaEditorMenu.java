package com.uxplima.kotl.adapter.inbound.gui;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import com.uxplima.kotl.adapter.PlayerPlace;
import com.uxplima.kotl.application.ArenaMarks;
import com.uxplima.kotl.application.EditArena;
import com.uxplima.kotl.application.message.Keys;
import com.uxplima.kotl.domain.ArenaDefinition;
import com.uxplima.kotl.domain.ArenaDefinition.Piece;
import com.uxplima.kotl.domain.EntryRules;
import com.uxplima.kotl.domain.GameModeChoice;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;

public final class ArenaEditorMenu {

    public static final String MENU = "editor";

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private static final String SET = "set";

    private static final String UNSET = "unset";

    private final Windows windows;
    private final EditArena editArena;
    private final ArenaMarks marks;
    private final ArenaListMenu list;
    private final Messages messages;

    public ArenaEditorMenu(
            MenuBindings bindings,
            Windows windows,
            EditArena editArena,
            ArenaMarks marks,
            ArenaListMenu list,
            Messages messages) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.editArena = Objects.requireNonNull(editArena, "editArena");
        this.marks = Objects.requireNonNull(marks, "marks");
        this.list = Objects.requireNonNull(list, "list");
        this.messages = Objects.requireNonNull(messages, "messages");

        Objects.requireNonNull(bindings, "bindings");
        bindings.placeholder("enter", context -> onOff(context, arena(context).joinOnEnter()));
        bindings.placeholder(
                "inventory", context -> onOff(context, arena(context).entry().clearInventory()));
        bindings.placeholder(
                "effects", context -> onOff(context, arena(context).entry().clearEffects()));
        bindings.placeholder(
                "mode",
                context -> plain(context, modeWord(arena(context).entry().gameMode())));
        for (Piece piece : Piece.values()) {
            bindings.placeholder(piece.id(), context -> where(context, piece));
            bindings.placeholder(piece.id() + "_state", context -> isSet(context, piece) ? SET : UNSET);
        }
        bindings.action("kotl:toggle", this::toggle);
        bindings.action("kotl:next-mode", this::nextMode);
        bindings.action("kotl:set-block", this::setBlock);
        bindings.action("kotl:mark-block", this::markBlock);
        bindings.action("kotl:set-point", this::setPoint);
    }

    public void open(Player player, String arenaId) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(arenaId, "arenaId");
        Optional<ArenaDefinition> found = editArena.find(arenaId);
        if (found.isEmpty()) {
            messages.send(player, Keys.MENU_EDITOR_GONE);
            list.open(player);
            return;
        }
        windows.open(player, MENU, found.get());
    }

    private static ArenaDefinition arena(MenuContext context) {
        return ArenaListMenu.definition(context);
    }

    private static boolean isSet(MenuContext context, Piece piece) {
        ArenaDefinition definition = arena(context);
        return piece.isBlock()
                ? definition.position(piece).isPresent()
                : definition.point(piece).isPresent();
    }

    private String where(MenuContext context, Piece piece) {
        ArenaDefinition definition = arena(context);
        if (piece.isBlock()) {
            return definition
                    .position(piece)
                    .map(block -> block.x() + " " + block.y() + " " + block.z())
                    .orElseGet(() -> plain(context, Keys.MENU_VALUE_UNSET));
        }
        return definition
                .point(piece)
                .map(point -> Math.round(point.x()) + " " + Math.round(point.y()) + " " + Math.round(point.z()))
                .orElseGet(() -> plain(context, Keys.MENU_VALUE_UNSET));
    }

    private void toggle(MenuActionContext context) {
        ArenaDefinition definition = arena(context.context());
        EntryRules entry = definition.entry();
        String id = definition.id().value();
        switch (context.arg()) {
            case "state" ->
                report(context.player(), definition.enabled() ? editArena.disable(id) : editArena.enable(id));
            case "enter" -> editArena.setJoinOnEnter(id, !definition.joinOnEnter());
            case "inventory" ->
                editArena.setEntry(id, new EntryRules(!entry.clearInventory(), entry.clearEffects(), entry.gameMode()));
            case "effects" ->
                editArena.setEntry(id, new EntryRules(entry.clearInventory(), !entry.clearEffects(), entry.gameMode()));
            default -> {}
        }
        open(context.player(), id);
    }

    private void nextMode(MenuActionContext context) {
        ArenaDefinition definition = arena(context.context());
        EntryRules entry = definition.entry();
        editArena.setEntry(
                definition.id().value(),
                new EntryRules(entry.clearInventory(), entry.clearEffects(), next(entry.gameMode())));
        open(context.player(), definition.id().value());
    }

    private void setBlock(MenuActionContext context) {
        ArenaDefinition definition = arena(context.context());
        Player player = context.player();
        Optional<Piece> piece = Piece.of(context.arg());
        if (piece.isEmpty()) {
            return;
        }
        editArena.setBlock(
                definition.id().value(), piece.get(), player.getWorld().getName(), PlayerPlace.blockOf(player));
        messages.send(
                player,
                Keys.ARENA_MARK_DONE,
                Text.placeholder("piece", piece.get().id()));
        open(player, definition.id().value());
    }

    private void markBlock(MenuActionContext context) {
        ArenaDefinition definition = arena(context.context());
        Player player = context.player();
        Optional<Piece> piece = Piece.of(context.arg());
        if (piece.isEmpty()) {
            return;
        }
        player.closeInventory();
        marks.ask(player.getUniqueId(), definition.id().value(), piece.get());
        messages.send(
                player,
                Keys.ARENA_MARK_PROMPT,
                Text.placeholder("piece", piece.get().id()));
    }

    private void setPoint(MenuActionContext context) {
        ArenaDefinition definition = arena(context.context());
        Player player = context.player();
        Optional<Piece> piece = Piece.of(context.arg());
        if (piece.isEmpty()) {
            return;
        }
        editArena.setPoint(definition.id().value(), piece.get(), PlayerPlace.pointOf(player));
        open(player, definition.id().value());
    }

    private void report(Player player, EditArena.Outcome outcome) {
        if (outcome instanceof EditArena.Outcome.NotReady notReady) {
            messages.send(player, Keys.ARENA_INCOMPLETE, Text.placeholder("missing", named(notReady.missing())));
        } else if (outcome instanceof EditArena.Outcome.Illegal illegal) {
            messages.send(player, Keys.of(illegal.fault()));
        }
    }

    private String onOff(MenuContext context, boolean on) {
        return plain(context, on ? Keys.MENU_VALUE_ON : Keys.MENU_VALUE_OFF);
    }

    private String plain(MenuContext context, MessageKey key) {
        return PLAIN.serialize(messages.render(context.viewer(), key));
    }

    private static String named(List<Piece> pieces) {
        return pieces.stream().map(Piece::id).collect(Collectors.joining(", "));
    }

    private static Keys modeWord(GameModeChoice mode) {
        return switch (mode) {
            case SURVIVAL -> Keys.MENU_VALUE_SURVIVAL;
            case CREATIVE -> Keys.MENU_VALUE_CREATIVE;
            case ADVENTURE -> Keys.MENU_VALUE_ADVENTURE;
            case SPECTATOR -> Keys.MENU_VALUE_SPECTATOR;
        };
    }

    private static GameModeChoice next(GameModeChoice mode) {
        return switch (mode) {
            case SURVIVAL -> GameModeChoice.CREATIVE;
            case CREATIVE -> GameModeChoice.ADVENTURE;
            case ADVENTURE -> GameModeChoice.SPECTATOR;
            case SPECTATOR -> GameModeChoice.SURVIVAL;
        };
    }
}
