package com.uxplima.kotl.adapter.inbound.command;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.StringTokenizer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import com.uxplima.kotl.adapter.PlayerPlace;
import com.uxplima.kotl.adapter.inbound.gui.ArenaMenus;
import com.uxplima.kotl.application.ArenaSessions;
import com.uxplima.kotl.application.EditArena;
import com.uxplima.kotl.application.StatsLedger;
import com.uxplima.kotl.application.message.Keys;
import com.uxplima.kotl.application.port.ArenaCatalog;
import com.uxplima.kotl.domain.ArenaDefinition;
import com.uxplima.kotl.domain.ArenaDefinition.Piece;
import com.uxplima.kotl.domain.BlockPos;
import com.uxplima.kotl.domain.EntryRules;
import com.uxplima.kotl.domain.ExitPoint;
import com.uxplima.kotl.domain.GameModeChoice;
import com.uxplima.kotl.domain.PlayerStats;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.PlayerNames;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthReport;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

@FromConfig(value = AdminCommand.KEY, fallbackName = "uxmkotl", description = "Administer King of the Ladder")
public final class AdminCommand {

    public static final String KEY = "uxmkotl";

    private static final String HERE = "here";

    private final ArenaCatalog catalog;
    private final EditArena editArena;
    private final ArenaMenus menus;
    private final ArenaSessions sessions;
    private final ConfigurationReload reload;
    private final Messages messages;
    private final String version;

    private final Scheduler scheduler;
    private final Supplier<List<HealthCheck>> health;
    private final StatsLedger ledger;

    public AdminCommand(
            ArenaCatalog catalog,
            EditArena editArena,
            ArenaMenus menus,
            ArenaSessions sessions,
            ConfigurationReload reload,
            Messages messages,
            String version,
            Scheduler scheduler,
            Supplier<List<HealthCheck>> health,
            StatsLedger ledger) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.editArena = Objects.requireNonNull(editArena, "editArena");
        this.menus = Objects.requireNonNull(menus, "menus");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.reload = Objects.requireNonNull(reload, "reload");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.version = Objects.requireNonNull(version, "version");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.health = Objects.requireNonNull(health, "health");
        this.ledger = Objects.requireNonNull(ledger, "ledger");
    }

    @Subcommand("")
    @Permission("uxmkotl.admin.version")
    public void root(Sender sender) {
        list(sender);
    }

    @FromConfig(value = "create", fallbackName = "create", description = "Write a new arena, empty and switched off")
    @Permission("uxmkotl.admin.create")
    public void create(
            Sender sender,
            @Arg("arena") String name,
            @Arg(value = "world", optional = true) @SuggestUsing(WorldSuggestions.KEY) String world) {
        @Nullable Player player = sender.player().orElse(null);
        String inWorld =
                world.isBlank() ? (player == null ? "" : player.getWorld().getName()) : world;
        if (inWorld.isBlank()) {
            messages.send(sender.bukkit(), Keys.ARENA_WORLD_NEEDED);
            return;
        }
        EditArena.Outcome outcome = editArena.create(name.toLowerCase(Locale.ROOT), inWorld);
        report(sender, outcome);
        if (player != null && outcome instanceof EditArena.Outcome.Created created) {
            menus.openEditor(player, created.definition().id().value());
        }
    }

    @FromConfig(value = "set", fallbackName = "set", description = "Set one piece of one arena")
    @Permission("uxmkotl.admin.edit")
    public void set(
            Sender sender,
            @Arg("arena") @SuggestUsing(ArenaSuggestions.KEY) String name,
            @Arg("piece") @SuggestUsing(PieceSuggestions.KEY) String piece,
            @Arg(value = "value", greedy = true) String value) {
        String id = name.toLowerCase(Locale.ROOT);
        String wanted = piece.toLowerCase(Locale.ROOT);
        String written = value.strip();

        switch (wanted) {
            case "world" -> report(sender, editArena.setWorld(id, written));
            case "name" -> report(sender, editArena.setDisplayName(id, written));
            case "join-on-enter" ->
                yesOrNo(sender, written).ifPresent(joins -> report(sender, editArena.setJoinOnEnter(id, joins)));
            case "clear-inventory", "clear-effects", "mode" -> setEntry(sender, id, wanted, written);
            default -> setPiece(sender, id, wanted, written);
        }
    }

    @FromConfig(
            value = "show",
            fallbackName = "show",
            description = "Print every piece of one arena, one per line, set or not")
    @Permission("uxmkotl.admin.list")
    public void show(Sender sender, @Arg("arena") @SuggestUsing(ArenaSuggestions.KEY) String name) {
        Optional<ArenaDefinition> found = editArena.find(name);
        if (found.isEmpty()) {
            messages.send(
                    sender.bukkit(), Keys.UNKNOWN_ARENA, Text.placeholder("arena", name.toLowerCase(Locale.ROOT)));
            return;
        }
        ArenaDefinition definition = found.get();
        messages.send(
                sender.bukkit(),
                Keys.ARENA_SHOW_HEADER,
                Text.placeholder("arena", definition.id().value()));
        line(sender, "name", definition.displayName());
        line(sender, "world", definition.world());
        line(sender, "corner1", written(definition.position(Piece.CORNER_ONE)));
        line(sender, "corner2", written(definition.position(Piece.CORNER_TWO)));
        line(sender, "plate", written(definition.position(Piece.PLATE)));
        line(sender, "spawn", writtenPoint(definition.point(Piece.SPAWN)));
        line(sender, "exit", writtenPoint(definition.point(Piece.EXIT)));
        line(sender, "enabled", String.valueOf(definition.enabled()));
        line(sender, "join-on-enter", String.valueOf(definition.joinOnEnter()));
        line(sender, "clear-inventory", String.valueOf(definition.entry().clearInventory()));
        line(sender, "clear-effects", String.valueOf(definition.entry().clearEffects()));
        line(sender, "mode", definition.entry().gameMode().name().toLowerCase(Locale.ROOT));
        definition.fault().ifPresent(fault -> messages.send(sender.bukkit(), Keys.of(fault)));
    }

    @FromConfig(value = "edit", fallbackName = "edit", description = "Open the editor for an arena")
    @Permission("uxmkotl.admin.edit")
    @PlayerOnly
    public void edit(Sender sender, @Arg("arena") @SuggestUsing(ArenaSuggestions.KEY) String name) {
        Player player = sender.player().orElseThrow();
        String id = name.toLowerCase(Locale.ROOT);
        if (editArena.find(id).isEmpty()) {
            messages.send(player, Keys.UNKNOWN_ARENA, Text.placeholder("arena", id));
            return;
        }
        menus.openEditor(player, id);
    }

    @FromConfig(value = "enable", fallbackName = "enable", description = "Switch an arena on")
    @Permission("uxmkotl.admin.enable")
    public void enable(Sender sender, @Arg("arena") @SuggestUsing(ArenaSuggestions.KEY) String name) {
        reportToggle(sender, editArena.enable(name), Keys.ARENA_ENABLED);
    }

    @FromConfig(value = "disable", fallbackName = "disable", description = "Switch an arena off")
    @Permission("uxmkotl.admin.disable")
    public void disable(Sender sender, @Arg("arena") @SuggestUsing(ArenaSuggestions.KEY) String name) {
        reportToggle(sender, editArena.disable(name), Keys.ARENA_TURNED_OFF);
    }

    @FromConfig(value = "delete", fallbackName = "delete", description = "Delete an arena")
    @Permission("uxmkotl.admin.delete")
    public void delete(Sender sender, @Arg("arena") @SuggestUsing(ArenaSuggestions.KEY) String name) {
        String id = name.toLowerCase(Locale.ROOT);
        Optional<ArenaDefinition> found = editArena.find(id);
        if (found.isEmpty()) {
            messages.send(sender.bukkit(), Keys.UNKNOWN_ARENA, Text.placeholder("arena", id));
            return;
        }
        ArenaDefinition definition = found.get();
        int inside = sessions.playersIn(definition.id()).size();
        if (inside > 0) {
            messages.send(
                    sender.bukkit(),
                    Keys.ARENA_IN_USE,
                    Text.placeholder("arena", definition.id().value()),
                    Text.placeholder("players", String.valueOf(inside)));
            return;
        }
        catalog.delete(definition.id());
        messages.send(
                sender.bukkit(),
                Keys.ARENA_DELETED,
                Text.placeholder("arena", definition.id().value()));
    }

    @FromConfig(value = "reset", fallbackName = "reset", description = "Take a player off the record and every board")
    @Permission("uxmkotl.admin.reset")
    public void reset(Sender sender, @Arg("player") @SuggestUsing(PlayerNames.KEY) String name) {
        Optional<PlayerStats> found = ledger.named(name);
        if (found.isEmpty()) {
            messages.send(sender.bukkit(), Keys.STATS_UNKNOWN, Text.placeholder("player", name));
            return;
        }
        PlayerStats player = found.get();
        scheduler.async(() -> {
            ledger.erase(player.player());
            messages.send(sender.bukkit(), Keys.STATS_RESET, Text.placeholder("player", player.name()));
        });
    }

    @FromConfig(
            value = "list",
            fallbackName = "list",
            description = "Every arena, as a menu for a player and as lines for the console")
    @Permission("uxmkotl.admin.list")
    public void list(Sender sender) {
        List<ArenaDefinition> all = catalog.definitions();
        Optional<Player> player = sender.player();
        if (player.isPresent() && !all.isEmpty()) {
            menus.openList(player.get());
            return;
        }
        if (all.isEmpty()) {
            messages.send(sender.bukkit(), Keys.ARENA_LIST_EMPTY);
            return;
        }
        messages.send(sender.bukkit(), Keys.ARENA_LIST_HEADER, Text.placeholder("count", String.valueOf(all.size())));
        for (ArenaDefinition definition : all) {
            messages.send(
                    sender.bukkit(),
                    definition.enabled() ? Keys.ARENA_LIST_ON : Keys.ARENA_LIST_OFF,
                    Text.placeholder("arena", definition.id().value()));
        }
    }

    @FromConfig(value = "tp", fallbackName = "tp", description = "Stand at the spawn of an arena")
    @Permission("uxmkotl.admin.tp")
    @PlayerOnly
    @SuppressWarnings("FutureReturnValueIgnored")
    public void teleport(Sender sender, @Arg("arena") @SuggestUsing(ArenaSuggestions.KEY) String name) {
        Player player = sender.player().orElseThrow();
        String id = name.toLowerCase(Locale.ROOT);
        Optional<ArenaDefinition> found = editArena.find(id);
        if (found.isEmpty()) {
            messages.send(player, Keys.UNKNOWN_ARENA, Text.placeholder("arena", id));
            return;
        }
        @Nullable ExitPoint spawn = found.get().spawn();
        if (spawn == null) {
            messages.send(
                    player,
                    Keys.ARENA_INCOMPLETE,
                    Text.placeholder("missing", named(found.get().missing())));
            return;
        }
        @Nullable World world = player.getServer().getWorld(spawn.world());
        if (world == null) {
            messages.send(player, Keys.WORLD_MISSING, Text.placeholder("world", spawn.world()));
            return;
        }
        player.teleportAsync(new Location(world, spawn.x(), spawn.y(), spawn.z(), spawn.yaw(), spawn.pitch()));
        messages.send(player, Keys.ARENA_TELEPORTED, Text.placeholder("arena", id));
    }

    @FromConfig(value = "reload", fallbackName = "reload", description = "Read the configuration and the content again")
    @Permission("uxmkotl.admin.reload")
    public void reload(Sender sender) {
        long startedAt = System.nanoTime();
        try {
            reload.run();
        } catch (RuntimeException reloadFailed) {
            messages.send(sender.bukkit(), Keys.RELOAD_FAILED);
            throw reloadFailed;
        }
        long millis = (System.nanoTime() - startedAt) / 1_000_000L;
        messages.send(sender.bukkit(), Keys.RELOADED, Text.placeholder("ms", String.valueOf(millis)));
    }

    @FromConfig(value = "version", fallbackName = "version", description = "Read the version this server runs")
    @Permission("uxmkotl.admin.version")
    public void version(Sender sender) {
        messages.send(sender.bukkit(), Keys.VERSION, Text.placeholder("version", version));
    }

    private void setEntry(Sender sender, String id, String setting, String written) {
        Optional<ArenaDefinition> definition = editArena.find(id);
        if (definition.isEmpty()) {
            messages.send(sender.bukkit(), Keys.UNKNOWN_ARENA, Text.placeholder("arena", id));
            return;
        }
        EntryRules entry = definition.get().entry();
        switch (setting) {
            case "clear-inventory" ->
                yesOrNo(sender, written)
                        .ifPresent(clears -> report(
                                sender,
                                editArena.setEntry(
                                        id, new EntryRules(clears, entry.clearEffects(), entry.gameMode()))));
            case "clear-effects" ->
                yesOrNo(sender, written)
                        .ifPresent(clears -> report(
                                sender,
                                editArena.setEntry(
                                        id, new EntryRules(entry.clearInventory(), clears, entry.gameMode()))));
            default ->
                modeOf(sender, written)
                        .ifPresent(mode -> report(
                                sender,
                                editArena.setEntry(
                                        id, new EntryRules(entry.clearInventory(), entry.clearEffects(), mode))));
        }
    }

    private Optional<Boolean> yesOrNo(Sender sender, String written) {
        String word = written.toLowerCase(Locale.ROOT);
        if (List.of("true", "yes", "on").contains(word)) {
            return Optional.of(true);
        }
        if (List.of("false", "no", "off").contains(word)) {
            return Optional.of(false);
        }
        messages.send(sender.bukkit(), Keys.ARENA_NOT_A_SWITCH, Text.placeholder("written", written));
        return Optional.empty();
    }

    private Optional<GameModeChoice> modeOf(Sender sender, String written) {
        for (GameModeChoice mode : GameModeChoice.values()) {
            if (mode.name().equalsIgnoreCase(written)) {
                return Optional.of(mode);
            }
        }
        messages.send(sender.bukkit(), Keys.ARENA_NO_SUCH_MODE, Text.placeholder("written", written));
        return Optional.empty();
    }

    private void setPiece(Sender sender, String id, String piece, String written) {
        Optional<Piece> wanted = Piece.of(piece);
        if (wanted.isEmpty()) {
            messages.send(sender.bukkit(), Keys.ARENA_NO_SUCH_PIECE, Text.placeholder("piece", piece));
            return;
        }
        if (wanted.get().isBlock()) {
            setBlock(sender, id, wanted.get(), written);
            return;
        }
        setPoint(sender, id, wanted.get(), written);
    }

    private void setBlock(Sender sender, String id, Piece piece, String written) {
        if (HERE.equalsIgnoreCase(written)) {
            Optional<Player> player = sender.player();
            if (player.isEmpty()) {
                messages.send(sender.bukkit(), Keys.ARENA_HERE_NEEDS_A_PLAYER);
                return;
            }
            Player standing = player.get();
            report(sender, editArena.setBlock(id, piece, standing.getWorld().getName(), PlayerPlace.blockOf(standing)));
            return;
        }
        Optional<BlockPos> at = blockOf(written);
        Optional<ArenaDefinition> definition = editArena.find(id);
        if (definition.isEmpty()) {
            messages.send(sender.bukkit(), Keys.UNKNOWN_ARENA, Text.placeholder("arena", id));
            return;
        }
        if (at.isEmpty()) {
            messages.send(sender.bukkit(), Keys.INVALID_POSITION, Text.placeholder("written", written));
            return;
        }
        report(sender, editArena.setBlock(id, piece, definition.get().world(), at.get()));
    }

    private void setPoint(Sender sender, String id, Piece piece, String written) {
        if (HERE.equalsIgnoreCase(written)) {
            Optional<Player> player = sender.player();
            if (player.isEmpty()) {
                messages.send(sender.bukkit(), Keys.ARENA_HERE_NEEDS_A_PLAYER);
                return;
            }
            report(sender, editArena.setPoint(id, piece, PlayerPlace.pointOf(player.get())));
            return;
        }
        Optional<ArenaDefinition> definition = editArena.find(id);
        if (definition.isEmpty()) {
            messages.send(sender.bukkit(), Keys.UNKNOWN_ARENA, Text.placeholder("arena", id));
            return;
        }
        Optional<BlockPos> at = blockOf(written);
        if (at.isEmpty()) {
            messages.send(sender.bukkit(), Keys.INVALID_POSITION, Text.placeholder("written", written));
            return;
        }
        BlockPos block = at.get();
        ExitPoint point =
                new ExitPoint(definition.get().world(), block.x() + 0.5d, block.y(), block.z() + 0.5d, 0f, 0f);
        report(sender, editArena.setPoint(id, piece, point));
    }

    private void report(Sender sender, EditArena.Outcome outcome) {
        switch (outcome) {
            case EditArena.Outcome.Created created ->
                messages.send(
                        sender.bukkit(),
                        Keys.ARENA_CREATED,
                        Text.placeholder("arena", created.definition().id().value()));
            case EditArena.Outcome.Updated updated -> {
                List<Piece> missing = updated.definition().missing();
                if (missing.isEmpty()) {
                    messages.send(
                            sender.bukkit(),
                            updated.definition().enabled() ? Keys.ARENA_SAVED : Keys.ARENA_READY,
                            Text.placeholder("arena", updated.definition().id().value()));
                } else {
                    messages.send(
                            sender.bukkit(),
                            Keys.ARENA_UPDATED,
                            Text.placeholder("arena", updated.definition().id().value()),
                            Text.placeholder("missing", named(missing)));
                }
            }
            case EditArena.Outcome.Shut shut -> {
                List<Piece> missing = shut.definition().missing();
                if (missing.isEmpty()) {
                    messages.send(
                            sender.bukkit(),
                            Keys.ARENA_SHUT_FAULT,
                            Text.placeholder("arena", shut.definition().id().value()));
                    shut.definition().fault().ifPresent(fault -> messages.send(sender.bukkit(), Keys.of(fault)));
                } else {
                    messages.send(
                            sender.bukkit(),
                            Keys.ARENA_SHUT_INCOMPLETE,
                            Text.placeholder("arena", shut.definition().id().value()),
                            Text.placeholder("missing", named(missing)));
                }
            }
            case EditArena.Outcome.Unknown unknown ->
                messages.send(sender.bukkit(), Keys.UNKNOWN_ARENA, Text.placeholder("arena", unknown.id()));
            case EditArena.Outcome.Exists exists ->
                messages.send(sender.bukkit(), Keys.ARENA_EXISTS, Text.placeholder("arena", exists.id()));
            case EditArena.Outcome.Rejected rejected -> messages.send(sender.bukkit(), Keys.INVALID_ID);
            case EditArena.Outcome.NotReady notReady ->
                messages.send(
                        sender.bukkit(), Keys.ARENA_INCOMPLETE, Text.placeholder("missing", named(notReady.missing())));
            case EditArena.Outcome.Illegal illegal -> messages.send(sender.bukkit(), Keys.of(illegal.fault()));
        }
    }

    private void reportToggle(Sender sender, EditArena.Outcome outcome, Keys done) {
        if (outcome instanceof EditArena.Outcome.Updated updated) {
            messages.send(
                    sender.bukkit(),
                    done,
                    Text.placeholder("arena", updated.definition().id().value()));
            return;
        }
        report(sender, outcome);
    }

    private void line(Sender sender, String piece, String value) {
        messages.send(
                sender.bukkit(),
                value.isBlank() ? Keys.ARENA_SHOW_UNSET : Keys.ARENA_SHOW_LINE,
                Text.placeholder("piece", piece),
                Text.placeholder("setting", value));
    }

    private static String named(List<Piece> pieces) {
        return pieces.stream().map(Piece::id).collect(Collectors.joining(", "));
    }

    private static String written(Optional<BlockPos> position) {
        return position.map(block -> block.x() + " " + block.y() + " " + block.z())
                .orElse("");
    }

    private static String writtenPoint(Optional<ExitPoint> point) {
        return point.map(place ->
                        block(place.x()) + " " + block(place.y()) + " " + block(place.z()) + " " + place.world())
                .orElse("");
    }

    private static long block(double coordinate) {
        return (long) Math.floor(coordinate);
    }

    private static Optional<BlockPos> blockOf(String written) {
        StringTokenizer parts = new StringTokenizer(written);
        if (parts.countTokens() != 3) {
            return Optional.empty();
        }
        try {
            return Optional.of(new BlockPos(
                    Integer.parseInt(parts.nextToken()),
                    Integer.parseInt(parts.nextToken()),
                    Integer.parseInt(parts.nextToken())));
        } catch (NumberFormatException notNumbers) {
            return Optional.empty();
        }
    }

    @FromConfig(
            value = "doctor",
            fallbackName = "doctor",
            description = "Say how this plugin is, in one line per thing that can be wrong")
    @Permission("uxmkotl.admin.doctor")
    public void doctor(Sender sender) {
        messages.send(sender.bukkit(), Keys.DOCTOR_HEADER);
        scheduler.async(() -> say(sender, HealthReport.run(health.get())));
    }

    private void say(Sender sender, HealthReport report) {
        for (HealthReport.Entry entry : report.entries()) {
            messages.send(
                    sender.bukkit(),
                    switch (entry.result().status()) {
                        case OK -> Keys.DOCTOR_OK;
                        case WARN -> Keys.DOCTOR_WARN;
                        case FAIL -> Keys.DOCTOR_FAIL;
                    },
                    Text.placeholder("check", entry.name()),
                    Text.placeholder("said", entry.result().message()));
        }
        messages.send(sender.bukkit(), report.hasFailure() ? Keys.DOCTOR_UNWELL : Keys.DOCTOR_WELL);
    }
}
