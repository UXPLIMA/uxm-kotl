package com.uxplima.kotl.application.port;

import java.util.UUID;

import com.uxplima.kotl.domain.Arena;

public interface ArenaGateway {

    void admit(UUID player, Arena arena, boolean teleport);

    void release(UUID player, Arena arena, boolean teleport);

    void repel(UUID player, Arena arena, double strength, double upward);

    boolean isOnline(UUID player);
}
