package com.uxplima.kotl.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public record ArenaId(String value) {

    private static final Pattern ALLOWED = Pattern.compile("[a-z0-9][a-z0-9-]{0,31}");

    public ArenaId {
        Objects.requireNonNull(value, "value");
        if (!ALLOWED.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "an arena id uses lower-case letters, digits and a hyphen, 1 to 32 long, got: " + value);
        }
    }

    public static boolean isValid(String candidate) {
        return candidate != null && ALLOWED.matcher(candidate).matches();
    }

    @Override
    public String toString() {
        return value;
    }
}
