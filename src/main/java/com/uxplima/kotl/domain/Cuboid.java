package com.uxplima.kotl.domain;

public record Cuboid(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {

    public Cuboid {
        if (minX > maxX || minY > maxY || minZ > maxZ) {
            throw new IllegalArgumentException("a Cuboid must be normalised; build it with Cuboid.of");
        }
    }

    public static Cuboid of(int x1, int y1, int z1, int x2, int y2, int z2) {
        return new Cuboid(
                Math.min(x1, x2),
                Math.min(y1, y2),
                Math.min(z1, z2),
                Math.max(x1, x2),
                Math.max(y1, y2),
                Math.max(z1, z2));
    }

    public static Cuboid of(BlockPos first, BlockPos second) {
        return of(first.x(), first.y(), first.z(), second.x(), second.y(), second.z());
    }

    public boolean contains(int x, int y, int z) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    public boolean contains(BlockPos block) {
        return contains(block.x(), block.y(), block.z());
    }

    public int sizeX() {
        return maxX - minX + 1;
    }

    public int sizeY() {
        return maxY - minY + 1;
    }

    public int sizeZ() {
        return maxZ - minZ + 1;
    }

    public BlockPos floorCentre() {
        return new BlockPos(minX + sizeX() / 2, minY, minZ + sizeZ() / 2);
    }
}
