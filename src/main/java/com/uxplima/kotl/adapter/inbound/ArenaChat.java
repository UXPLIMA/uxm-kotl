package com.uxplima.kotl.adapter.inbound;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.kotl.application.ArenaSessions;
import com.uxplima.kotl.domain.ArenaId;
import com.uxplima.uxmlib.common.Durations;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;

public final class ArenaChat {

    private final Server server;
    private final ArenaSessions sessions;
    private final Messages messages;

    public ArenaChat(Server server, ArenaSessions sessions, Messages messages) {
        this.server = Objects.requireNonNull(server, "server");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    public void tell(UUID player, MessageKey key, TagResolver... resolvers) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(key, "key");
        Player target = server.getPlayer(player);
        if (target != null) {
            messages.send(target, key, resolvers);
        }
    }

    public void announce(ArenaId arena, MessageKey key, TagResolver... resolvers) {
        Objects.requireNonNull(arena, "arena");
        Objects.requireNonNull(key, "key");
        sessions.playersIn(arena).forEach(member -> tell(member.player(), key, resolvers));
    }

    public String time(Duration duration) {
        Objects.requireNonNull(duration, "duration");
        return Durations.format(duration);
    }
}
