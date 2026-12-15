package com.uxplima.kotl.domain;

import java.util.Objects;

public record Arena(
        ArenaId id,
        String displayName,
        String world,
        Cuboid boundary,
        BlockPos plate,
        ExitPoint spawn,
        ExitPoint exit,
        EntryRules entry,
        boolean enabled,
        boolean joinOnEnter) {

    public Arena {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(boundary, "boundary");
        Objects.requireNonNull(plate, "plate");
        Objects.requireNonNull(spawn, "spawn");
        Objects.requireNonNull(exit, "exit");
        Objects.requireNonNull(entry, "entry");
        if (world.isBlank()) {
            throw new IllegalArgumentException("the world of arena " + id + " must not be blank");
        }
        if (!boundary.contains(plate)) {
            throw new IllegalArgumentException("the plate of arena " + id + " is outside its own boundary");
        }
    }

    public Arena withEnabled(boolean nowEnabled) {
        return new Arena(id, displayName, world, boundary, plate, spawn, exit, entry, nowEnabled, joinOnEnter);
    }

    public Arena withEntry(EntryRules newEntry) {
        return new Arena(id, displayName, world, boundary, plate, spawn, exit, newEntry, enabled, joinOnEnter);
    }

    public Arena withPlate(BlockPos newPlate) {
        return new Arena(id, displayName, world, boundary, newPlate, spawn, exit, entry, enabled, joinOnEnter);
    }

    public Arena withSpawn(ExitPoint newSpawn) {
        return new Arena(id, displayName, world, boundary, plate, newSpawn, exit, entry, enabled, joinOnEnter);
    }

    public Arena withJoinOnEnter(boolean nowJoinOnEnter) {
        return new Arena(id, displayName, world, boundary, plate, spawn, exit, entry, enabled, nowJoinOnEnter);
    }

    public Arena withExit(ExitPoint newExit) {
        return new Arena(id, displayName, world, boundary, plate, spawn, newExit, entry, enabled, joinOnEnter);
    }
}
