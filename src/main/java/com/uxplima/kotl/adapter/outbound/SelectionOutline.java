package com.uxplima.kotl.adapter.outbound;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.kotl.adapter.EditingArenas;
import com.uxplima.kotl.application.port.ArenaCatalog;
import com.uxplima.kotl.domain.ArenaDefinition;
import com.uxplima.kotl.domain.Cuboid;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.scheduler.TaskHandle;

public final class SelectionOutline implements AutoCloseable {

    private static final int OUTLINE_LIMIT = 600;

    private static final class Drawn {

        private final Cuboid box;
        private final double spacing;
        private final double[] points;

        private Drawn(Cuboid box, double spacing, double[] points) {
            this.box = box;
            this.spacing = spacing;
            this.points = points;
        }

        private boolean matches(Cuboid other, double otherSpacing) {
            return box.equals(other) && spacing == otherSpacing;
        }
    }

    private final Server server;
    private final Scheduler scheduler;
    private final EditingArenas editing;
    private final ArenaCatalog catalog;
    private final PluginSettings settings;
    private final Map<UUID, TaskHandle> tasks = new ConcurrentHashMap<>();
    private final Map<UUID, Drawn> drawn = new ConcurrentHashMap<>();

    public SelectionOutline(
            Server server, Scheduler scheduler, EditingArenas editing, ArenaCatalog catalog, PluginSettings settings) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.editing = Objects.requireNonNull(editing, "editing");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    public void follow(UUID operator) {
        Objects.requireNonNull(operator, "operator");
        if (edited(operator).isEmpty()) {
            stop(operator);
            return;
        }
        if (!settings.current().outline().enabled() || tasks.containsKey(operator)) {
            return;
        }
        Player player = server.getPlayer(operator);
        if (player == null) {
            return;
        }
        PluginSettings.Outline outline = settings.current().outline();
        tasks.put(
                operator,
                scheduler.entityTimer(player, outline.period(), outline.period(), handle -> draw(player, handle)));
    }

    @Override
    public void close() {
        tasks.values().forEach(TaskHandle::cancel);
        tasks.clear();
        drawn.clear();
    }

    private void stop(UUID operator) {
        TaskHandle task = tasks.remove(operator);
        if (task != null) {
            task.cancel();
        }
        drawn.remove(operator);
    }

    private void draw(Player player, TaskHandle handle) {
        UUID operator = player.getUniqueId();
        PluginSettings.Outline outline = settings.current().outline();
        ArenaDefinition definition = edited(operator).orElse(null);
        if (definition == null || !outline.enabled() || !player.isOnline()) {
            handle.cancel();
            tasks.remove(operator);
            drawn.remove(operator);
            return;
        }
        if (!player.getWorld().getName().equals(definition.world())) {
            return;
        }
        Cuboid box = boxOf(definition).orElse(null);
        if (box == null) {
            return;
        }
        Particle.DustOptions dust = new Particle.DustOptions(outline.colour(), 1.0f);
        Location cursor = new Location(player.getWorld(), 0d, 0d, 0d);
        double[] points = pointsFor(operator, box, outline.spacing());
        for (int index = 0; index < points.length; index += 3) {
            cursor.setX(points[index]);
            cursor.setY(points[index + 1]);
            cursor.setZ(points[index + 2]);
            player.spawnParticle(Particle.DUST, cursor, 1, 0d, 0d, 0d, 0d, dust);
        }
    }

    private double[] pointsFor(UUID operator, Cuboid box, double spacing) {
        Drawn existing = drawn.get(operator);
        if (existing != null && existing.matches(box, spacing)) {
            return existing.points;
        }
        double[] points = outlinePoints(box, spacing);
        drawn.put(operator, new Drawn(box, spacing, points));
        return points;
    }

    private Optional<ArenaDefinition> edited(UUID operator) {
        return editing.of(operator).flatMap(catalog::definition);
    }

    private static Optional<Cuboid> boxOf(ArenaDefinition definition) {
        Optional<Cuboid> whole = definition.box();
        if (whole.isPresent()) {
            return whole;
        }
        return Optional.ofNullable(definition.cornerOne() != null ? definition.cornerOne() : definition.cornerTwo())
                .map(corner -> Cuboid.of(corner, corner));
    }

    static double[] outlinePoints(Cuboid box, double spacing) {
        double minX = box.minX();
        double minY = box.minY();
        double minZ = box.minZ();
        double maxX = box.maxX() + 1d;
        double maxY = box.maxY() + 1d;
        double maxZ = box.maxZ() + 1d;

        List<double[]> edges = List.of(
                new double[] {minX, minY, minZ, maxX, minY, minZ},
                new double[] {minX, minY, maxZ, maxX, minY, maxZ},
                new double[] {minX, maxY, minZ, maxX, maxY, minZ},
                new double[] {minX, maxY, maxZ, maxX, maxY, maxZ},
                new double[] {minX, minY, minZ, minX, minY, maxZ},
                new double[] {maxX, minY, minZ, maxX, minY, maxZ},
                new double[] {minX, maxY, minZ, minX, maxY, maxZ},
                new double[] {maxX, maxY, minZ, maxX, maxY, maxZ},
                new double[] {minX, minY, minZ, minX, maxY, minZ},
                new double[] {maxX, minY, minZ, maxX, maxY, minZ},
                new double[] {minX, minY, maxZ, minX, maxY, maxZ},
                new double[] {maxX, minY, maxZ, maxX, maxY, maxZ});

        List<Double> flat = new ArrayList<>();
        for (double[] edge : edges) {
            addEdge(flat, edge, spacing);
        }
        int size = Math.min(flat.size(), OUTLINE_LIMIT * 3);
        double[] points = new double[size];
        for (int index = 0; index < size; index++) {
            points[index] = flat.get(index);
        }
        return points;
    }

    private static void addEdge(List<Double> flat, double[] edge, double spacing) {
        double length = Math.sqrt(squared(edge[3] - edge[0]) + squared(edge[4] - edge[1]) + squared(edge[5] - edge[2]));
        int steps = Math.max(1, (int) Math.round(length / spacing));
        for (int step = 0; step <= steps; step++) {
            double ratio = (double) step / steps;
            flat.add(edge[0] + (edge[3] - edge[0]) * ratio);
            flat.add(edge[1] + (edge[4] - edge[1]) * ratio);
            flat.add(edge[2] + (edge[5] - edge[2]) * ratio);
        }
    }

    private static double squared(double value) {
        return value * value;
    }
}
