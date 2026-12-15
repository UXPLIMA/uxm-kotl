package com.uxplima.kotl.adapter.inbound.listener;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import com.uxplima.kotl.adapter.inbound.ArenaMoments;
import com.uxplima.kotl.adapter.outbound.PluginSettings;
import com.uxplima.kotl.application.ArenaSessions;
import com.uxplima.kotl.application.LeaveArena;
import com.uxplima.kotl.application.RecordKill;
import com.uxplima.kotl.domain.ExitPoint;
import com.uxplima.uxmlib.text.Text;

public final class ArenaSessionListener implements Listener {

    private final ArenaSessions sessions;
    private final LeaveArena leaveArena;
    private final RecordKill recordKill;
    private final PluginSettings settings;
    private final ArenaMoments moments;

    public ArenaSessionListener(
            ArenaSessions sessions,
            LeaveArena leaveArena,
            RecordKill recordKill,
            PluginSettings settings,
            ArenaMoments moments) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.leaveArena = Objects.requireNonNull(leaveArena, "leaveArena");
        this.recordKill = Objects.requireNonNull(recordKill, "recordKill");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.moments = Objects.requireNonNull(moments, "moments");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        leaveArena.run(event.getPlayer().getUniqueId(), LeaveArena.Exit.GONE);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Optional<RecordKill.Killer> killer = Optional.ofNullable(victim.getKiller())
                .map(player -> new RecordKill.Killer(player.getUniqueId(), player.getName()));

        RecordKill.Outcome outcome = recordKill.run(victim.getUniqueId(), killer);
        switch (outcome) {
            case RecordKill.Outcome.Counted counted -> {
                moments.fire(victim, settings.current().effects().fell());
                moments.fire(
                        counted.killer(),
                        settings.current().effects().knockedOff(),
                        Text.placeholder("player", victim.getName()));
            }
            case RecordKill.Outcome.NoKiller ignored ->
                moments.fire(victim, settings.current().effects().fell());
            case RecordKill.Outcome.NotPlaying ignored -> {}
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onRespawn(PlayerRespawnEvent event) {
        sessions.memberOf(event.getPlayer().getUniqueId()).ifPresent(member -> {
            ExitPoint spawn = member.arena().spawn();
            World world = event.getPlayer().getServer().getWorld(spawn.world());
            if (world != null) {
                event.setRespawnLocation(
                        new Location(world, spawn.x(), spawn.y(), spawn.z(), spawn.yaw(), spawn.pitch()));
            }
        });
    }
}
