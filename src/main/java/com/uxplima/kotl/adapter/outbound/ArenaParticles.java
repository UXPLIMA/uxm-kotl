package com.uxplima.kotl.adapter.outbound;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;

import com.uxplima.kotl.application.ArenaSessions;
import com.uxplima.kotl.application.port.ArenaCatalog;
import com.uxplima.kotl.domain.Arena;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.scheduler.TaskHandle;
import org.slf4j.Logger;

public final class ArenaParticles implements AutoCloseable {

    private final Server server;
    private final Scheduler scheduler;
    private final ArenaCatalog catalog;
    private final ArenaSessions sessions;
    private final PluginSettings settings;
    private final Logger logger;
    private final List<TaskHandle> tasks = new ArrayList<>();

    public ArenaParticles(
            Server server,
            Scheduler scheduler,
            ArenaCatalog catalog,
            ArenaSessions sessions,
            PluginSettings settings,
            Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public void install() {
        close();
        PluginSettings.Snapshot snapshot = settings.current();
        for (Arena arena : catalog.all()) {
            if (arena.enabled()) {
                start(arena, snapshot);
            }
        }
    }

    @Override
    public void close() {
        tasks.forEach(TaskHandle::cancel);
        tasks.clear();
    }

    private void start(Arena arena, PluginSettings.Snapshot snapshot) {
        World world = server.getWorld(arena.world());
        if (world == null) {
            logger.warn("Arena {} names the world {}, which the server has not loaded", arena.id(), arena.world());
            return;
        }
        Location anchor = new Location(
                world,
                arena.plate().x() + 0.5d,
                arena.plate().y(),
                arena.plate().z() + 0.5d);

        if (snapshot.ring().enabled()) {
            startRing(arena, world, anchor, snapshot.ring());
        }
    }

    private void startRing(Arena arena, World world, Location anchor, PluginSettings.CrownRing ring) {
        Particle.DustOptions dust = new Particle.DustOptions(ring.colour(), ring.size());
        Location cursor = anchor.clone();
        tasks.add(scheduler.regionTimer(
                anchor, ring.period(), ring.period(), handle -> drawRing(arena, world, cursor, dust, ring)));
    }

    private void drawRing(
            Arena arena, World world, Location cursor, Particle.DustOptions dust, PluginSettings.CrownRing ring) {
        UUID king = sessions.kingOf(arena.id()).orElse(null);
        if (king == null) {
            return;
        }
        Player player = server.getPlayer(king);
        if (player == null || !player.getWorld().equals(world)) {
            return;
        }
        Location head = player.getEyeLocation();
        double y = head.getY() + ring.height();
        for (int point = 0; point < ring.points(); point++) {
            double angle = 2d * Math.PI * point / ring.points();
            cursor.setX(head.getX() + ring.radius() * Math.cos(angle));
            cursor.setY(y);
            cursor.setZ(head.getZ() + ring.radius() * Math.sin(angle));
            world.spawnParticle(Particle.DUST, cursor, 1, 0d, 0d, 0d, 0d, dust);
        }
    }
}
