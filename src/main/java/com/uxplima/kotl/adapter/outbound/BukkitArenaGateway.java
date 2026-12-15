package com.uxplima.kotl.adapter.outbound;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.util.Vector;

import com.uxplima.kotl.adapter.PlayerPlace;
import com.uxplima.kotl.application.port.ArenaGateway;
import com.uxplima.kotl.domain.Arena;
import com.uxplima.kotl.domain.ExitPoint;
import com.uxplima.kotl.domain.GameModeChoice;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.jspecify.annotations.Nullable;

public final class BukkitArenaGateway implements ArenaGateway, Listener {

    private static final class Belongings {

        private final GameMode gameMode;
        private final ItemStack @Nullable [] contents;

        private Belongings(GameMode gameMode, ItemStack @Nullable [] contents) {
            this.gameMode = gameMode;
            this.contents = contents;
        }
    }

    private final Server server;
    private final Scheduler scheduler;
    private final KnockbackStick stick;
    private final Map<UUID, Belongings> taken = new ConcurrentHashMap<>();

    public BukkitArenaGateway(Server server, Scheduler scheduler, KnockbackStick stick) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.stick = Objects.requireNonNull(stick, "stick");
    }

    @Override
    public void admit(UUID player, Arena arena, boolean teleport) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(arena, "arena");
        withPlayer(player, target -> {
            taken.put(player, snapshot(target, arena));
            apply(target, arena);
            if (teleport) {
                teleport(target, locationOf(arena.spawn(), PlayerPlace.of(target)));
            }
        });
    }

    @Override
    public void release(UUID player, Arena arena, boolean teleport) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(arena, "arena");
        withPlayer(player, target -> {
            restore(target);
            if (teleport) {
                teleport(target, locationOf(arena.exit(), PlayerPlace.of(target)));
            }
        });
    }

    @Override
    public void repel(UUID player, Arena arena, double strength, double upward) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(arena, "arena");
        withPlayer(player, target -> target.setVelocity(pushOf(target, arena, strength, upward)));
    }

    @Override
    public boolean isOnline(UUID player) {
        Objects.requireNonNull(player, "player");
        return server.getPlayer(player) != null;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (taken.containsKey(player.getUniqueId())) {
            scheduler.entity(player, () -> restore(player));
        }
    }

    private Belongings snapshot(Player player, Arena arena) {
        ItemStack[] contents = arena.entry().clearInventory()
                ? player.getInventory().getContents().clone()
                : null;
        return new Belongings(player.getGameMode(), contents);
    }

    private void apply(Player player, Arena arena) {
        player.setGameMode(gameModeOf(arena.entry().gameMode()));
        if (arena.entry().clearInventory()) {
            player.getInventory().clear();
        }
        if (arena.entry().clearEffects()) {
            player.getActivePotionEffects().stream().map(PotionEffect::getType).forEach(player::removePotionEffect);
        }
        stick.give(player);
    }

    private void restore(Player player) {
        Belongings belongings = taken.remove(player.getUniqueId());
        if (belongings == null) {
            return;
        }
        player.setGameMode(belongings.gameMode);
        ItemStack[] contents = belongings.contents;
        if (contents != null) {
            player.getInventory().setContents(contents);
        }
    }

    private static Vector pushOf(Player player, Arena arena, double strength, double upward) {
        Vector away = PlayerPlace.of(player)
                .toVector()
                .subtract(new Vector(
                        arena.plate().x() + 0.5d,
                        arena.plate().y(),
                        arena.plate().z() + 0.5d));
        away.setY(0d);
        if (away.lengthSquared() < 1.0e-4d) {
            away = PlayerPlace.of(player).getDirection().setY(0d).multiply(-1d);
        }
        if (away.lengthSquared() < 1.0e-4d) {
            away = new Vector(1d, 0d, 0d);
        }
        return away.normalize().multiply(strength).setY(upward);
    }

    @SuppressWarnings("FutureReturnValueIgnored")
    private static void teleport(Player player, Location destination) {
        player.teleportAsync(destination);
    }

    private void withPlayer(UUID id, java.util.function.Consumer<Player> work) {
        Player player = server.getPlayer(id);
        if (player == null) {
            return;
        }
        scheduler.entity(player, () -> work.accept(player));
    }

    private Location locationOf(ExitPoint point, Location fallback) {
        World world = server.getWorld(point.world());
        if (world == null) {
            return fallback;
        }
        return new Location(world, point.x(), point.y(), point.z(), point.yaw(), point.pitch());
    }

    private static GameMode gameModeOf(GameModeChoice choice) {
        return switch (choice) {
            case SURVIVAL -> GameMode.SURVIVAL;
            case CREATIVE -> GameMode.CREATIVE;
            case ADVENTURE -> GameMode.ADVENTURE;
            case SPECTATOR -> GameMode.SPECTATOR;
        };
    }
}
