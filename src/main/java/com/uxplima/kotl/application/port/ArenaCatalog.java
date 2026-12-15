package com.uxplima.kotl.application.port;

import java.util.List;
import java.util.Optional;

import com.uxplima.kotl.domain.Arena;
import com.uxplima.kotl.domain.ArenaDefinition;
import com.uxplima.kotl.domain.ArenaId;

public interface ArenaCatalog {

    Optional<Arena> byId(ArenaId id);

    List<Arena> all();

    Optional<ArenaDefinition> definition(ArenaId id);

    List<ArenaDefinition> definitions();

    List<Arena> enterable(String world);

    void save(ArenaDefinition definition);

    boolean delete(ArenaId id);

    void reload();
}
