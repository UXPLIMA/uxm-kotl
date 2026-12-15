package com.uxplima.kotl.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import com.uxplima.kotl.adapter.inbound.ArenaChat;
import com.uxplima.kotl.adapter.inbound.ArenaMoments;
import com.uxplima.kotl.adapter.outbound.PluginSettings;
import com.uxplima.kotl.application.ArenaSessions;
import com.uxplima.kotl.application.ClaimCrown;
import com.uxplima.kotl.application.EndReign;
import com.uxplima.kotl.application.JoinArena;
import com.uxplima.kotl.application.LeaveArena;
import com.uxplima.kotl.application.port.ArenaCatalog;
import com.uxplima.kotl.application.port.ArenaGateway;
import com.uxplima.kotl.domain.Arena;
import com.uxplima.uxmlib.text.Text;

public final class ArenaMoveListener implements Listener {

    private final ArenaSessions sessions;
    private final ArenaCatalog catalog;
    private final JoinArena joinArena;
    private final ClaimCrown claimCrown;
    private final EndReign endReign;
    private final LeaveArena leaveArena;
    private final ArenaGateway gateway;
    private final PluginSettings settings;
    private final ArenaChat chat;
    private final ArenaMoments moments;

    public ArenaMoveListener(
            ArenaSessions sessions,
            ArenaCatalog catalog,
            JoinArena joinArena,
            ClaimCrown claimCrown,
            EndReign endReign,
            LeaveArena leaveArena,
            ArenaGateway gateway,
            PluginSettings settings,
            ArenaChat chat,
            ArenaMoments moments) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.joinArena = Objects.requireNonNull(joinArena, "joinArena");
        this.claimCrown = Objects.requireNonNull(claimCrown, "claimCrown");
        this.endReign = Objects.requireNonNull(endReign, "endReign");
        this.leaveArena = Objects.requireNonNull(leaveArena, "leaveArena");
        this.gateway = Objects.requireNonNull(gateway, "gateway");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.chat = Objects.requireNonNull(chat, "chat");
        this.moments = Objects.requireNonNull(moments, "moments");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        Location from = event.getFrom();
        int x = to.getBlockX();
        int y = to.getBlockY();
        int z = to.getBlockZ();
        if (from.getBlockX() == x && from.getBlockY() == y && from.getBlockZ() == z) {
            return;
        }

        Player player = event.getPlayer();
        ArenaSessions.Member member = sessions.memberOrNull(player.getUniqueId());
        if (member == null) {
            walkIn(player, from, to, x, y, z);
            return;
        }

        Arena arena = member.arena();
        if (!arena.boundary().contains(x, y, z)) {
            stepOut(player, arena);
            return;
        }
        if (arena.plate().is(x, y, z)) {
            stepOnPlate(player, arena);
        } else if (sessions.isKing(player.getUniqueId(), arena.id())) {
            stepOffPlate(player);
        }
    }

    private void walkIn(Player player, Location from, Location to, int x, int y, int z) {
        World world = to.getWorld();
        for (Arena arena : catalog.enterable(world.getName())) {
            if (!arena.boundary().contains(x, y, z)) {
                continue;
            }
            if (world.equals(from.getWorld())
                    && arena.boundary().contains(from.getBlockX(), from.getBlockY(), from.getBlockZ())) {
                return;
            }
            if (joinArena.enter(player.getUniqueId(), player.getName(), arena) instanceof JoinArena.Outcome.Joined) {
                moments.fire(
                        player,
                        arena.id(),
                        settings.current().effects().joined(),
                        Text.placeholder("arena", arena.displayName()));
            }
            return;
        }
    }

    private void stepOut(Player player, Arena arena) {
        if (leaveArena.run(player.getUniqueId(), LeaveArena.Exit.IN_PLACE) instanceof LeaveArena.Outcome.Left left) {
            left.reign()
                    .ifPresent(ended -> moments.fire(
                            player,
                            arena.id(),
                            settings.current().effects().dethroned(),
                            Text.placeholder("time", chat.time(ended.held()))));
            moments.fire(
                    player,
                    arena.id(),
                    settings.current().effects().left(),
                    Text.placeholder("arena", arena.displayName()));
        }
    }

    private void stepOffPlate(Player player) {
        endReign.run(player.getUniqueId())
                .ifPresent(ended -> moments.fire(
                        player,
                        settings.current().effects().dethroned(),
                        Text.placeholder("time", chat.time(ended.held()))));
    }

    private void stepOnPlate(Player player, Arena arena) {
        PluginSettings.Snapshot snapshot = settings.current();
        switch (claimCrown.run(player.getUniqueId(), snapshot.claimCooldown())) {
            case ClaimCrown.Outcome.Crowned crowned -> crown(player, arena, crowned);
            case ClaimCrown.Outcome.Blocked blocked -> refuse(player, arena, blocked, snapshot.repel());
            case ClaimCrown.Outcome.AlreadyKing ignored -> {}
            case ClaimCrown.Outcome.NotPlaying ignored -> {}
        }
    }

    private void crown(Player player, Arena arena, ClaimCrown.Outcome.Crowned crowned) {
        moments.fire(
                player,
                arena.id(),
                settings.current().effects().crowned(),
                Text.placeholder("arena", arena.displayName()),
                Text.placeholder("king", player.getName()));
        crowned.previous()
                .ifPresent(ended -> moments.fire(
                        ended.king(),
                        settings.current().effects().dethroned(),
                        Text.placeholder("time", chat.time(ended.held()))));
    }

    private void refuse(Player player, Arena arena, ClaimCrown.Outcome.Blocked blocked, PluginSettings.Repel repel) {
        moments.fire(
                player,
                arena.id(),
                settings.current().effects().claimBlocked(),
                Text.placeholder("time", chat.time(blocked.remaining())));
        if (repel.enabled()) {
            gateway.repel(player.getUniqueId(), arena, repel.strength(), repel.upward());
        }
    }
}
