package com.uxplima.kotl.domain;

public record BlockPos(int x, int y, int z) {

    public boolean is(int x, int y, int z) {
        return this.x == x && this.y == y && this.z == z;
    }
}
