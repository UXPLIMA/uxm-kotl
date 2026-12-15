package com.uxplima.kotl.adapter.outbound;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import com.uxplima.kotl.application.port.ArenaCatalog;
import com.uxplima.kotl.domain.Arena;
import com.uxplima.kotl.domain.ArenaDefinition;
import com.uxplima.kotl.domain.ArenaId;
import com.uxplima.kotl.domain.BlockPos;
import com.uxplima.kotl.domain.EntryRules;
import com.uxplima.kotl.domain.ExitPoint;
import com.uxplima.kotl.domain.GameModeChoice;
import com.uxplima.uxmlib.config.ConfigException;
import com.uxplima.uxmlib.config.HoconConfig;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;

public final class FileArenaCatalog implements ArenaCatalog {

    private static final String SUFFIX = ".conf";

    private final Path folder;
    private final Logger logger;
    private final Map<ArenaId, ArenaDefinition> definitions = new ConcurrentHashMap<>();

    private volatile Map<String, List<Arena>> enterable = Map.of();

    private volatile Runnable changed = () -> {};

    public FileArenaCatalog(Path folder, Logger logger) {
        this.folder = Objects.requireNonNull(folder, "folder");
        this.logger = Objects.requireNonNull(logger, "logger");
        reload();
    }

    @Override
    public Optional<Arena> byId(ArenaId id) {
        Objects.requireNonNull(id, "id");
        return definition(id).flatMap(ArenaDefinition::arena);
    }

    @Override
    public Optional<ArenaDefinition> definition(ArenaId id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(definitions.get(id));
    }

    @Override
    public List<ArenaDefinition> definitions() {
        return definitions.values().stream()
                .sorted(Comparator.comparing(definition -> definition.id().value()))
                .toList();
    }

    @Override
    public List<Arena> enterable(String world) {
        Objects.requireNonNull(world, "world");
        return enterable.getOrDefault(world, List.of());
    }

    @Override
    public List<Arena> all() {
        return definitions().stream()
                .map(ArenaDefinition::arena)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public void save(ArenaDefinition definition) {
        Objects.requireNonNull(definition, "definition");
        write(definition);
        definitions.put(definition.id(), definition);
        reindex();
        changed.run();
    }

    public void onChange(Runnable listener) {
        this.changed = Objects.requireNonNull(listener, "listener");
    }

    @Override
    public boolean delete(ArenaId id) {
        Objects.requireNonNull(id, "id");
        if (definitions.remove(id) == null) {
            return false;
        }
        reindex();
        changed.run();
        try {
            Files.deleteIfExists(folder.resolve(id.value() + SUFFIX));
        } catch (IOException undeletable) {
            logger.warn("The arena {} is deleted, but its file is still there", id.value(), undeletable);
        }
        return true;
    }

    @Override
    public void reload() {
        List<ArenaDefinition> read = readAll();
        definitions.keySet().retainAll(read.stream().map(ArenaDefinition::id).toList());
        read.forEach(definition -> definitions.put(definition.id(), definition));
        reindex();
    }

    private void reindex() {
        Map<String, List<Arena>> byWorld = new java.util.HashMap<>();
        for (Arena arena : all()) {
            if (arena.enabled() && arena.joinOnEnter()) {
                byWorld.computeIfAbsent(arena.world(), world -> new ArrayList<>())
                        .add(arena);
            }
        }
        byWorld.replaceAll((world, found) -> List.copyOf(found));
        enterable = Map.copyOf(byWorld);
    }

    private List<ArenaDefinition> readAll() {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        List<ArenaDefinition> found = new ArrayList<>();
        try (Stream<Path> files = Files.list(folder)) {
            for (Path file : files.filter(path -> path.getFileName().toString().endsWith(SUFFIX))
                    .toList()) {
                readOne(file).ifPresent(found::add);
            }
        } catch (IOException unreadableFolder) {
            throw new UncheckedIOException("cannot list the arena folder " + folder, unreadableFolder);
        }
        return found;
    }

    private void warnIfUnplayable(ArenaDefinition definition) {
        if (!definition.enabled() || definition.arena().isPresent()) {
            return;
        }
        if (!definition.isComplete()) {
            logger.warn(
                    "The arena {} is switched on and still has pieces to set: {}",
                    definition.id().value(),
                    definition.missing().stream().map(ArenaDefinition.Piece::id).toList());
            return;
        }
        definition
                .fault()
                .ifPresent(fault -> logger.warn(
                        "The arena {} is switched on and cannot be played in: {}",
                        definition.id().value(),
                        fault.id()));
    }

    private Optional<ArenaDefinition> readOne(Path file) {
        String name = file.getFileName().toString();
        String id = name.substring(0, name.length() - SUFFIX.length());
        if (!ArenaId.isValid(id)) {
            logger.warn("Skipping the arena file {}: its name is not a valid arena id", file);
            return Optional.empty();
        }
        try {
            ArenaDefinition definition = parse(new ArenaId(id), HoconConfig.load(file));
            warnIfUnplayable(definition);
            return Optional.of(definition);
        } catch (RuntimeException unreadableArena) {
            logger.warn("Skipping the arena file {}", file, unreadableArena);
            return Optional.empty();
        }
    }

    private static boolean has(HoconConfig config, Object... path) {
        ConfigurationNode node = config.nodeAt(path);
        return !node.virtual() && !node.empty();
    }

    private static ArenaDefinition parse(ArenaId id, HoconConfig config) {
        String world = config.getString("world", "");
        return new ArenaDefinition(
                id,
                config.getString("display-name", id.value()),
                world,
                corner(config, "x1", "y1", "z1"),
                corner(config, "x2", "y2", "z2"),
                block(config, "plate"),
                point(config, "spawn", world),
                point(config, "exit", world),
                entry(config),
                config.getBoolean("enabled", true),
                config.getBoolean("join-on-enter", true));
    }

    private static @Nullable BlockPos corner(HoconConfig config, String x, String y, String z) {
        if (!has(config, "boundary", x)) {
            return null;
        }
        return new BlockPos(
                config.getInt("boundary." + x, 0),
                config.getInt("boundary." + y, 0),
                config.getInt("boundary." + z, 0));
    }

    private static @Nullable BlockPos block(HoconConfig config, String section) {
        if (!has(config, section, "x")) {
            return null;
        }
        return new BlockPos(
                config.getInt(section + ".x", 0), config.getInt(section + ".y", 0), config.getInt(section + ".z", 0));
    }

    private static @Nullable ExitPoint point(HoconConfig config, String section, String defaultWorld) {
        if (!has(config, section, "x")) {
            return null;
        }
        String world = config.getString(section + ".world", defaultWorld);
        if (world.isBlank()) {
            return null;
        }
        return new ExitPoint(
                world,
                config.getDouble(section + ".x", 0d),
                config.getDouble(section + ".y", 0d),
                config.getDouble(section + ".z", 0d),
                (float) config.getDouble(section + ".yaw", 0d),
                (float) config.getDouble(section + ".pitch", 0d));
    }

    private static EntryRules entry(HoconConfig config) {
        String mode = config.getString("entry.game-mode", GameModeChoice.ADVENTURE.name())
                .toUpperCase(Locale.ROOT);
        return new EntryRules(
                config.getBoolean("entry.clear-inventory", true),
                config.getBoolean("entry.clear-effects", true),
                GameModeChoice.valueOf(mode));
    }

    private void write(ArenaDefinition definition) {
        Path file = folder.resolve(definition.id().value() + SUFFIX);
        try {
            Files.createDirectories(folder);
        } catch (IOException noFolder) {
            throw new UncheckedIOException("cannot create the arena folder " + folder, noFolder);
        }
        HoconConfig config = HoconConfig.load(file);
        writeFields(config, definition);
        config.save();
    }

    private static void writeFields(HoconConfig config, ArenaDefinition definition) {
        set(config, definition.displayName(), "display-name");
        set(config, definition.enabled(), "enabled");
        set(config, definition.joinOnEnter(), "join-on-enter");
        set(config, definition.world(), "world");

        writeCorner(config, definition.cornerOne(), "x1", "y1", "z1");
        writeCorner(config, definition.cornerTwo(), "x2", "y2", "z2");
        writeBlock(config, "plate", definition.plate());
        writePoint(config, "spawn", definition.spawn());
        writePoint(config, "exit", definition.exit());

        set(config, definition.entry().clearInventory(), "entry", "clear-inventory");
        set(config, definition.entry().clearEffects(), "entry", "clear-effects");
        set(config, definition.entry().gameMode().name(), "entry", "game-mode");
    }

    private static void writeCorner(HoconConfig config, @Nullable BlockPos corner, String x, String y, String z) {
        set(config, corner == null ? null : corner.x(), "boundary", x);
        set(config, corner == null ? null : corner.y(), "boundary", y);
        set(config, corner == null ? null : corner.z(), "boundary", z);
    }

    private static void writeBlock(HoconConfig config, String section, @Nullable BlockPos block) {
        set(config, block == null ? null : block.x(), section, "x");
        set(config, block == null ? null : block.y(), section, "y");
        set(config, block == null ? null : block.z(), section, "z");
    }

    private static void writePoint(HoconConfig config, String section, @Nullable ExitPoint point) {
        set(config, point == null ? null : point.world(), section, "world");
        set(config, point == null ? null : point.x(), section, "x");
        set(config, point == null ? null : point.y(), section, "y");
        set(config, point == null ? null : point.z(), section, "z");
        set(config, point == null ? null : point.yaw(), section, "yaw");
        set(config, point == null ? null : point.pitch(), section, "pitch");
    }

    private static void set(HoconConfig config, @Nullable Object value, Object... path) {
        try {
            config.nodeAt(path).set(value);
        } catch (SerializationException cannotWrite) {
            throw new ConfigException("cannot write " + String.join(".", stringify(path)), cannotWrite);
        }
    }

    private static List<String> stringify(Object... path) {
        return java.util.Arrays.stream(path).map(String::valueOf).toList();
    }
}
