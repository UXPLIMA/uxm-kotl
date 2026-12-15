package com.uxplima.kotl.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;

import com.uxplima.kotl.application.port.ArenaCatalog;
import com.uxplima.kotl.domain.ArenaDefinition;
import com.uxplima.kotl.domain.ArenaDefinition.Piece;
import com.uxplima.kotl.domain.ArenaId;
import com.uxplima.kotl.domain.BlockPos;
import com.uxplima.kotl.domain.EntryRules;
import com.uxplima.kotl.domain.ExitPoint;

public final class EditArena {

    private final ArenaCatalog catalog;

    public EditArena(ArenaCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
    }

    public sealed interface Outcome {

        record Created(ArenaDefinition definition) implements Outcome {}

        record Updated(ArenaDefinition definition) implements Outcome {}

        record Shut(ArenaDefinition definition) implements Outcome {}

        record Unknown(String id) implements Outcome {}

        record Exists(String id) implements Outcome {}

        record Rejected(String value) implements Outcome {}

        record NotReady(List<Piece> missing) implements Outcome {}

        record Illegal(ArenaDefinition.Fault fault) implements Outcome {}
    }

    public Outcome create(String id, String world) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(world, "world");
        if (!ArenaId.isValid(id)) {
            return new Outcome.Rejected(id);
        }
        ArenaId arenaId = new ArenaId(id);
        if (catalog.definition(arenaId).isPresent()) {
            return new Outcome.Exists(arenaId.value());
        }
        ArenaDefinition created = ArenaDefinition.empty(arenaId, world);
        catalog.save(created);
        return new Outcome.Created(created);
    }

    public Outcome setBlock(String id, Piece piece, String world, BlockPos at) {
        Objects.requireNonNull(piece, "piece");
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(at, "at");
        if (!piece.isBlock()) {
            return new Outcome.Rejected(piece.id());
        }
        return change(id, definition -> definition.inWorld(world).with(piece, at));
    }

    public Outcome setPoint(String id, Piece piece, ExitPoint point) {
        Objects.requireNonNull(piece, "piece");
        Objects.requireNonNull(point, "point");
        if (piece.isBlock()) {
            return new Outcome.Rejected(piece.id());
        }
        if (piece == Piece.SPAWN) {
            return change(id, definition -> definition.inWorld(point.world()).withPoint(piece, point));
        }
        return change(id, definition -> definition.withPoint(piece, point));
    }

    public Outcome setWorld(String id, String world) {
        Objects.requireNonNull(world, "world");
        return change(id, definition -> definition.inWorld(world));
    }

    public Outcome setDisplayName(String id, String displayName) {
        Objects.requireNonNull(displayName, "displayName");
        return change(id, definition -> definition.withDisplayName(displayName));
    }

    public Outcome setEntry(String id, EntryRules entry) {
        Objects.requireNonNull(entry, "entry");
        return change(id, definition -> definition.withEntry(entry));
    }

    public Outcome setJoinOnEnter(String id, boolean joinOnEnter) {
        return change(id, definition -> definition.withJoinOnEnter(joinOnEnter));
    }

    public Outcome enable(String id) {
        Optional<ArenaDefinition> found = find(id);
        if (found.isEmpty()) {
            return new Outcome.Unknown(id);
        }
        ArenaDefinition definition = found.get();
        List<Piece> missing = definition.missing();
        if (!missing.isEmpty()) {
            return new Outcome.NotReady(missing);
        }
        Optional<ArenaDefinition.Fault> fault = definition.fault();
        if (fault.isPresent()) {
            return new Outcome.Illegal(fault.get());
        }
        return write(definition.withEnabled(true));
    }

    public Outcome disable(String id) {
        return change(id, definition -> definition.withEnabled(false));
    }

    public Optional<ArenaDefinition> find(String id) {
        Objects.requireNonNull(id, "id");
        if (!ArenaId.isValid(id)) {
            return Optional.empty();
        }
        return catalog.definition(new ArenaId(id));
    }

    private Outcome change(String id, UnaryOperator<ArenaDefinition> edit) {
        Objects.requireNonNull(id, "id");
        Optional<ArenaDefinition> found = find(id);
        if (found.isEmpty()) {
            return new Outcome.Unknown(id);
        }
        return write(edit.apply(found.get()));
    }

    private Outcome write(ArenaDefinition definition) {
        if (definition.enabled() && definition.arena().isEmpty()) {
            ArenaDefinition shut = definition.withEnabled(false);
            catalog.save(shut);
            return new Outcome.Shut(shut);
        }
        catalog.save(definition);
        return new Outcome.Updated(definition);
    }
}
