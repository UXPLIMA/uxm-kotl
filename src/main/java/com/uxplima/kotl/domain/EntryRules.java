package com.uxplima.kotl.domain;

import java.util.Objects;

public record EntryRules(boolean clearInventory, boolean clearEffects, GameModeChoice gameMode) {

    public EntryRules {
        Objects.requireNonNull(gameMode, "gameMode");
    }

    public static EntryRules standard() {
        return new EntryRules(true, true, GameModeChoice.ADVENTURE);
    }
}
