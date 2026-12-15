package com.uxplima.kotl.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

public record ArenaDefinition(
        ArenaId id,
        String displayName,
        String world,
        @Nullable BlockPos cornerOne,
        @Nullable BlockPos cornerTwo,
        @Nullable BlockPos plate,
        @Nullable ExitPoint spawn,
        @Nullable ExitPoint exit,
        EntryRules entry,
        boolean enabled,
        boolean joinOnEnter) {

    public enum Piece {
        CORNER_ONE,
        CORNER_TWO,
        PLATE,
        SPAWN,
        EXIT;

        public String id() {
            return switch (this) {
                case CORNER_ONE -> "corner1";
                case CORNER_TWO -> "corner2";
                case PLATE -> "plate";
                case SPAWN -> "spawn";
                case EXIT -> "exit";
            };
        }

        public boolean isBlock() {
            return this == CORNER_ONE || this == CORNER_TWO || this == PLATE;
        }

        public static Optional<Piece> of(String written) {
            Objects.requireNonNull(written, "written");
            String wanted = written.toLowerCase(Locale.ROOT);
            for (Piece piece : values()) {
                if (piece.id().equals(wanted)) {
                    return Optional.of(piece);
                }
            }
            return Optional.empty();
        }
    }

    public enum Fault {
        PLATE_OUTSIDE_BOUNDARY;

        public String id() {
            return "plate-outside-boundary";
        }
    }

    public ArenaDefinition {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(entry, "entry");
        if (world.isBlank()) {
            throw new IllegalArgumentException("the world of arena " + id + " must not be blank");
        }
    }

    public static ArenaDefinition empty(ArenaId id, String world) {
        return new ArenaDefinition(
                id, id.value(), world, null, null, null, null, null, EntryRules.standard(), false, true);
    }

    public static ArenaDefinition of(Arena arena) {
        Objects.requireNonNull(arena, "arena");
        Cuboid box = arena.boundary();
        return new ArenaDefinition(
                arena.id(),
                arena.displayName(),
                arena.world(),
                new BlockPos(box.minX(), box.minY(), box.minZ()),
                new BlockPos(box.maxX(), box.maxY(), box.maxZ()),
                arena.plate(),
                arena.spawn(),
                arena.exit(),
                arena.entry(),
                arena.enabled(),
                arena.joinOnEnter());
    }

    public List<Piece> missing() {
        List<Piece> absent = new ArrayList<>();
        if (cornerOne == null) {
            absent.add(Piece.CORNER_ONE);
        }
        if (cornerTwo == null) {
            absent.add(Piece.CORNER_TWO);
        }
        if (plate == null) {
            absent.add(Piece.PLATE);
        }
        if (spawn == null) {
            absent.add(Piece.SPAWN);
        }
        if (exit == null) {
            absent.add(Piece.EXIT);
        }
        return List.copyOf(absent);
    }

    public boolean isComplete() {
        return missing().isEmpty();
    }

    public Optional<Fault> fault() {
        if (!isComplete()) {
            return Optional.empty();
        }
        return Cuboid.of(Objects.requireNonNull(cornerOne), Objects.requireNonNull(cornerTwo))
                        .contains(Objects.requireNonNull(plate))
                ? Optional.empty()
                : Optional.of(Fault.PLATE_OUTSIDE_BOUNDARY);
    }

    public Optional<Arena> arena() {
        if (!isComplete() || fault().isPresent()) {
            return Optional.empty();
        }
        return Optional.of(new Arena(
                id,
                displayName,
                world,
                Cuboid.of(Objects.requireNonNull(cornerOne), Objects.requireNonNull(cornerTwo)),
                Objects.requireNonNull(plate),
                Objects.requireNonNull(spawn),
                Objects.requireNonNull(exit),
                entry,
                enabled,
                joinOnEnter));
    }

    public ArenaDefinition inWorld(String newWorld) {
        Objects.requireNonNull(newWorld, "newWorld");
        if (world.equals(newWorld)) {
            return this;
        }
        return new ArenaDefinition(
                id, displayName, newWorld, null, null, null, null, exit, entry, enabled, joinOnEnter);
    }

    public ArenaDefinition with(Piece piece, BlockPos position) {
        Objects.requireNonNull(piece, "piece");
        Objects.requireNonNull(position, "position");
        return switch (piece) {
            case CORNER_ONE ->
                new ArenaDefinition(
                        id, displayName, world, position, cornerTwo, plate, spawn, exit, entry, enabled, joinOnEnter);
            case CORNER_TWO ->
                new ArenaDefinition(
                        id, displayName, world, cornerOne, position, plate, spawn, exit, entry, enabled, joinOnEnter);
            case PLATE ->
                new ArenaDefinition(
                        id,
                        displayName,
                        world,
                        cornerOne,
                        cornerTwo,
                        position,
                        spawn,
                        exit,
                        entry,
                        enabled,
                        joinOnEnter);
            case SPAWN, EXIT -> throw new IllegalArgumentException(piece.id() + " is a place, not a block");
        };
    }

    public ArenaDefinition withPoint(Piece piece, ExitPoint point) {
        Objects.requireNonNull(piece, "piece");
        Objects.requireNonNull(point, "point");
        return switch (piece) {
            case SPAWN ->
                new ArenaDefinition(
                        id, displayName, world, cornerOne, cornerTwo, plate, point, exit, entry, enabled, joinOnEnter);
            case EXIT ->
                new ArenaDefinition(
                        id, displayName, world, cornerOne, cornerTwo, plate, spawn, point, entry, enabled, joinOnEnter);
            case CORNER_ONE, CORNER_TWO, PLATE -> throw new IllegalArgumentException(piece.id() + " is a block");
        };
    }

    public ArenaDefinition withDisplayName(String newDisplayName) {
        Objects.requireNonNull(newDisplayName, "newDisplayName");
        return new ArenaDefinition(
                id, newDisplayName, world, cornerOne, cornerTwo, plate, spawn, exit, entry, enabled, joinOnEnter);
    }

    public ArenaDefinition withEntry(EntryRules newEntry) {
        Objects.requireNonNull(newEntry, "newEntry");
        return new ArenaDefinition(
                id, displayName, world, cornerOne, cornerTwo, plate, spawn, exit, newEntry, enabled, joinOnEnter);
    }

    public ArenaDefinition withEnabled(boolean open) {
        return new ArenaDefinition(
                id, displayName, world, cornerOne, cornerTwo, plate, spawn, exit, entry, open, joinOnEnter);
    }

    public ArenaDefinition withJoinOnEnter(boolean nowJoinOnEnter) {
        return new ArenaDefinition(
                id, displayName, world, cornerOne, cornerTwo, plate, spawn, exit, entry, enabled, nowJoinOnEnter);
    }

    public Optional<BlockPos> position(Piece piece) {
        Objects.requireNonNull(piece, "piece");
        return switch (piece) {
            case CORNER_ONE -> Optional.ofNullable(cornerOne);
            case CORNER_TWO -> Optional.ofNullable(cornerTwo);
            case PLATE -> Optional.ofNullable(plate);
            case SPAWN, EXIT -> Optional.empty();
        };
    }

    public Optional<ExitPoint> point(Piece piece) {
        Objects.requireNonNull(piece, "piece");
        return switch (piece) {
            case SPAWN -> Optional.ofNullable(spawn);
            case EXIT -> Optional.ofNullable(exit);
            case CORNER_ONE, CORNER_TWO, PLATE -> Optional.empty();
        };
    }

    public Optional<Cuboid> box() {
        if (cornerOne == null || cornerTwo == null) {
            return Optional.empty();
        }
        return Optional.of(Cuboid.of(cornerOne, cornerTwo));
    }
}
