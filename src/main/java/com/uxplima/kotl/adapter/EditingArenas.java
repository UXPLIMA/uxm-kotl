package com.uxplima.kotl.adapter;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import com.uxplima.kotl.domain.ArenaId;

public final class EditingArenas {

    private final Map<UUID, ArenaId> editing = new ConcurrentHashMap<>();
    private volatile Consumer<UUID> onChange = operator -> {};

    public void watch(Consumer<UUID> watcher) {
        this.onChange = Objects.requireNonNull(watcher, "watcher");
    }

    public void editing(UUID operator, ArenaId arena) {
        Objects.requireNonNull(operator, "operator");
        Objects.requireNonNull(arena, "arena");
        editing.put(operator, arena);
        onChange.accept(operator);
    }

    public Optional<ArenaId> of(UUID operator) {
        Objects.requireNonNull(operator, "operator");
        return Optional.ofNullable(editing.get(operator));
    }

    public void clear(UUID operator) {
        Objects.requireNonNull(operator, "operator");
        editing.remove(operator);
        onChange.accept(operator);
    }
}
