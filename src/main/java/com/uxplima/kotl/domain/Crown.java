package com.uxplima.kotl.domain;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public sealed interface Crown permits Crown.Vacant, Crown.Held {

    static Crown vacant() {
        return Vacant.INSTANCE;
    }

    Optional<UUID> king();

    record Vacant() implements Crown {

        private static final Vacant INSTANCE = new Vacant();

        @Override
        public Optional<UUID> king() {
            return Optional.empty();
        }
    }

    record Held(Reign reign) implements Crown {

        public Held {
            Objects.requireNonNull(reign, "reign");
        }

        @Override
        public Optional<UUID> king() {
            return Optional.of(reign.king());
        }
    }
}
