package com.uxplima.kotl.application;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.uxplima.kotl.domain.Arena;
import com.uxplima.kotl.domain.ArenaId;
import com.uxplima.kotl.domain.Crown;
import com.uxplima.kotl.domain.Throne;
import org.jspecify.annotations.Nullable;

public final class ArenaSessions {

    public record Member(UUID player, String name, Arena arena) {

        public Member {
            Objects.requireNonNull(player, "player");
            Objects.requireNonNull(name, "name");
            Objects.requireNonNull(arena, "arena");
        }

        public ArenaId arenaId() {
            return arena.id();
        }
    }

    private final Map<UUID, Member> members = new ConcurrentHashMap<>();
    private final Map<ArenaId, Throne> thrones = new ConcurrentHashMap<>();

    public Optional<Member> memberOf(UUID player) {
        Objects.requireNonNull(player, "player");
        return Optional.ofNullable(members.get(player));
    }

    public @Nullable Member memberOrNull(UUID player) {
        Objects.requireNonNull(player, "player");
        return members.get(player);
    }

    public boolean isPlaying(UUID player) {
        Objects.requireNonNull(player, "player");
        return members.containsKey(player);
    }

    public void enter(UUID player, String name, Arena arena) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(arena, "arena");
        members.put(player, new Member(player, name, arena));
    }

    public Optional<Member> exit(UUID player) {
        Objects.requireNonNull(player, "player");
        return Optional.ofNullable(members.remove(player));
    }

    public List<Member> playersIn(ArenaId arena) {
        Objects.requireNonNull(arena, "arena");
        return members.values().stream()
                .filter(member -> member.arenaId().equals(arena))
                .toList();
    }

    public Throne throneOf(ArenaId arena) {
        Objects.requireNonNull(arena, "arena");
        return thrones.computeIfAbsent(arena, ignored -> new Throne());
    }

    public Optional<UUID> kingOf(ArenaId arena) {
        return throneOf(arena).crown().king();
    }

    public boolean isKing(UUID player, ArenaId arena) {
        Objects.requireNonNull(player, "player");
        return throneOf(arena).crown() instanceof Crown.Held held
                && held.reign().king().equals(player);
    }

    public List<Member> everyone() {
        return List.copyOf(members.values());
    }

    public void forget(ArenaId arena) {
        Objects.requireNonNull(arena, "arena");
        thrones.remove(arena);
    }

    public Set<ArenaId> crownedArenas() {
        return Collections.unmodifiableSet(thrones.keySet());
    }
}
