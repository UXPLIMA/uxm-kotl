package com.uxplima.kotl.adapter.outbound;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import org.bukkit.inventory.ItemStack;

import com.uxplima.uxmlib.packet.item.ItemView;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class KnockbackStickView implements ItemView {

    private final KnockbackStick stick;
    private final Function<UUID, Optional<Locale>> languageOf;
    private final Function<UUID, @Nullable String> nameOf;

    public KnockbackStickView(
            KnockbackStick stick,
            Function<UUID, Optional<Locale>> languageOf,
            Function<UUID, @Nullable String> nameOf) {
        this.stick = Objects.requireNonNull(stick, "stick");
        this.languageOf = Objects.requireNonNull(languageOf, "languageOf");
        this.nameOf = Objects.requireNonNull(nameOf, "nameOf");
    }

    @Override
    public ItemStack shownTo(UUID viewer, ItemStack real) {
        if (!stick.isStick(real)) {
            return real;
        }
        return languageOf
                .apply(viewer)
                .map(language -> stick.worded(real, language, nameOf.apply(viewer)))
                .orElse(real);
    }
}
