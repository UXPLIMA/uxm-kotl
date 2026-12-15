package com.uxplima.kotl.application;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.uxplima.kotl.domain.ArenaDefinition.Piece;

public final class ArenaMarks {

    public record Pending(String arena, Piece piece) {

        public Pending {
            Objects.requireNonNull(arena, "arena");
            Objects.requireNonNull(piece, "piece");
        }
    }

    private final Map<UUID, Pending> pending = new ConcurrentHashMap<>();

    public void ask(UUID operator, String arena, Piece piece) {
        Objects.requireNonNull(operator, "operator");
        pending.put(operator, new Pending(arena, piece));
    }

    public Optional<Pending> take(UUID operator) {
        Objects.requireNonNull(operator, "operator");
        return Optional.ofNullable(pending.remove(operator));
    }

    public boolean isAsked(UUID operator) {
        Objects.requireNonNull(operator, "operator");
        return pending.containsKey(operator);
    }

    public boolean forget(UUID operator) {
        Objects.requireNonNull(operator, "operator");
        return pending.remove(operator) != null;
    }
}
