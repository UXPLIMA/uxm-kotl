package com.uxplima.kotl.adapter.inbound.listener;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.kotl.adapter.inbound.gui.ArenaEditorMenu;
import com.uxplima.kotl.application.ArenaMarks;
import com.uxplima.kotl.application.EditArena;
import com.uxplima.kotl.application.message.Keys;
import com.uxplima.kotl.domain.BlockPos;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

public final class MarkListener implements Listener {

    private final ArenaMarks marks;
    private final EditArena editArena;
    private final ArenaEditorMenu editor;
    private final Messages messages;

    public MarkListener(ArenaMarks marks, EditArena editArena, ArenaEditorMenu editor, Messages messages) {
        this.marks = Objects.requireNonNull(marks, "marks");
        this.editArena = Objects.requireNonNull(editArena, "editArena");
        this.editor = Objects.requireNonNull(editor, "editor");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!marks.isAsked(player.getUniqueId())) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            if (event.getAction() == Action.LEFT_CLICK_AIR && marks.forget(player.getUniqueId())) {
                messages.send(player, Keys.ARENA_MARK_CANCELLED);
            }
            return;
        }
        Optional<ArenaMarks.Pending> asked = marks.take(player.getUniqueId());
        if (asked.isEmpty()) {
            return;
        }
        event.setCancelled(true);

        ArenaMarks.Pending pending = asked.get();
        editArena.setBlock(
                pending.arena(),
                pending.piece(),
                block.getWorld().getName(),
                new BlockPos(block.getX(), block.getY(), block.getZ()));
        messages.send(
                player,
                Keys.ARENA_MARK_DONE,
                Text.placeholder("piece", pending.piece().id()));
        editor.open(player, pending.arena());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        marks.forget(event.getPlayer().getUniqueId());
    }
}
