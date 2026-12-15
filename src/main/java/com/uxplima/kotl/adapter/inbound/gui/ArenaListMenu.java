package com.uxplima.kotl.adapter.inbound.gui;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import com.uxplima.kotl.application.ArenaSessions;
import com.uxplima.kotl.application.EditArena;
import com.uxplima.kotl.application.message.Keys;
import com.uxplima.kotl.application.port.ArenaCatalog;
import com.uxplima.kotl.domain.ArenaDefinition;
import com.uxplima.kotl.domain.ArenaDefinition.Piece;
import com.uxplima.uxmlib.gui.input.InputResult;
import com.uxplima.uxmlib.gui.input.InputType;
import com.uxplima.uxmlib.gui.input.PlayerInput;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;

public final class ArenaListMenu {

    public static final String MENU = "list";

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private final Windows windows;
    private final ArenaCatalog catalog;
    private final EditArena editArena;
    private final ArenaSessions sessions;
    private final PlayerInput input;
    private final Messages messages;

    private volatile BiConsumer<Player, String> openEditor = (player, arena) -> {};

    public ArenaListMenu(
            MenuBindings bindings,
            Windows windows,
            ArenaCatalog catalog,
            EditArena editArena,
            ArenaSessions sessions,
            PlayerInput input,
            Messages messages) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.editArena = Objects.requireNonNull(editArena, "editArena");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.input = Objects.requireNonNull(input, "input");
        this.messages = Objects.requireNonNull(messages, "messages");

        Objects.requireNonNull(bindings, "bindings");
        bindings.list("kotl:arenas", context -> catalog.definitions());
        bindings.placeholder("arena", context -> definition(context).displayName());
        bindings.placeholder("state", this::state);
        bindings.placeholder("arena_state", ArenaListMenu::arenaState);
        bindings.placeholder("missing", context -> named(definition(context).missing()));
        bindings.placeholder(
                "enabled", context -> Boolean.toString(definition(context).enabled()));
        bindings.action(
                "kotl:edit",
                context -> openEditor.accept(
                        context.player(), definition(context.context()).id().value()));
        bindings.action("kotl:delete", this::delete);
        bindings.action("kotl:create", this::askForName);
        bindings.action("kotl:list", context -> open(context.player()));
    }

    public void editorOpensWith(BiConsumer<Player, String> opener) {
        this.openEditor = Objects.requireNonNull(opener, "opener");
    }

    public void open(Player player) {
        Objects.requireNonNull(player, "player");
        windows.open(player, MENU, null);
    }

    static ArenaDefinition definition(MenuContext context) {
        Object entry = context.entry().orElse(null);
        if (entry instanceof ArenaDefinition shown) {
            return shown;
        }
        return context.subject(ArenaDefinition.class);
    }

    private static String arenaState(MenuContext context) {
        ArenaDefinition definition = definition(context);
        if (!definition.missing().isEmpty()) {
            return "incomplete";
        }
        return definition.enabled() ? "on" : "off";
    }

    private String state(MenuContext context) {
        ArenaDefinition definition = definition(context);
        List<Piece> missing = definition.missing();
        if (!missing.isEmpty()) {
            return plain(context, Keys.MENU_VALUE_INCOMPLETE, Text.placeholder("missing", named(missing)));
        }
        return plain(context, definition.enabled() ? Keys.MENU_VALUE_ON : Keys.MENU_VALUE_OFF);
    }

    private void delete(MenuActionContext context) {
        ArenaDefinition definition = definition(context.context());
        Player player = context.player();
        int inside = sessions.playersIn(definition.id()).size();
        if (inside > 0) {
            messages.send(
                    player,
                    Keys.ARENA_IN_USE,
                    Text.placeholder("arena", definition.id().value()),
                    Text.placeholder("players", String.valueOf(inside)));
            open(player);
            return;
        }
        catalog.delete(definition.id());
        messages.send(
                player,
                Keys.ARENA_DELETED,
                Text.placeholder("arena", definition.id().value()));
        open(player);
    }

    private void askForName(MenuActionContext context) {
        Player player = context.player();
        player.closeInventory();
        input.open(
                player,
                InputType.ANVIL,
                messages.render(player, Keys.ARENA_NAME_PROMPT),
                result -> onNamed(player, result));
    }

    private void onNamed(Player player, InputResult result) {
        if (!(result instanceof InputResult.Submitted submitted)) {
            open(player);
            return;
        }
        EditArena.Outcome outcome =
                editArena.create(submitted.text().strip(), player.getWorld().getName());
        switch (outcome) {
            case EditArena.Outcome.Created created ->
                openEditor.accept(player, created.definition().id().value());
            case EditArena.Outcome.Exists exists -> {
                messages.send(player, Keys.ARENA_EXISTS, Text.placeholder("arena", exists.id()));
                open(player);
            }
            default -> {
                messages.send(player, Keys.INVALID_ID);
                open(player);
            }
        }
    }

    private String plain(MenuContext context, MessageKey key, TagResolver... resolvers) {
        return PLAIN.serialize(messages.render(context.viewer(), key, resolvers));
    }

    private static String named(List<Piece> missing) {
        return missing.stream().map(Piece::id).collect(Collectors.joining(", "));
    }
}
