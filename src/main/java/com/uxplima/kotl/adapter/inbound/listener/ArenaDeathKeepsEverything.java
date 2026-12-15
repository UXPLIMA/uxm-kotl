package com.uxplima.kotl.adapter.inbound.listener;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public final class ArenaDeathKeepsEverything implements Listener {

    private final Predicate<UUID> playing;

    public ArenaDeathKeepsEverything(Predicate<UUID> playing) {
        this.playing = Objects.requireNonNull(playing, "playing");
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDeath(PlayerDeathEvent event) {
        if (!playing.test(event.getEntity().getUniqueId())) {
            return;
        }
        event.setKeepInventory(true);
        event.getDrops().clear();
        event.setKeepLevel(true);
        event.setDroppedExp(0);
    }
}
