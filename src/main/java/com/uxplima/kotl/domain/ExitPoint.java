package com.uxplima.kotl.domain;

import java.util.Objects;

public record ExitPoint(String world, double x, double y, double z, float yaw, float pitch) {

    public ExitPoint {
        Objects.requireNonNull(world, "world");
        if (world.isBlank()) {
            throw new IllegalArgumentException("a world name must not be blank");
        }
        requireFinite("x", x);
        requireFinite("y", y);
        requireFinite("z", z);
    }

    private static void requireFinite(String name, double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be a finite number, got: " + value);
        }
    }
}
