package com.uxplima.kotl.application.port;

import java.util.UUID;

public interface Rewards {

    void forClaim(UUID player, String name);

    void forKill(UUID player, String name);
}
