package com.uxplima.kotl.adapter;

import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.uxplima.kotl.domain.BlockPos;
import com.uxplima.kotl.domain.ExitPoint;

public final class PlayerPlace {

    private PlayerPlace() {}

    public static Location of(Player player) {
        Objects.requireNonNull(player, "player");
        return Objects.requireNonNull(player.getLocation(), "an online player always has a location");
    }

    public static BlockPos blockOf(Player player) {
        Location where = of(player);
        return new BlockPos(where.getBlockX(), where.getBlockY(), where.getBlockZ());
    }

    public static ExitPoint pointOf(Player player) {
        Location where = of(player);
        return new ExitPoint(
                player.getWorld().getName(),
                where.getX(),
                where.getY(),
                where.getZ(),
                where.getYaw(),
                where.getPitch());
    }
}
