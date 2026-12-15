package com.uxplima.kotl.adapter.outbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.bukkit.Color;

import com.uxplima.kotl.domain.MoneyGrant;
import com.uxplima.uxmlib.board.BoardSettings;
import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import org.jspecify.annotations.Nullable;

public final class PluginSettings {

    public static boolean bringUpToDate(Path file, ClassLoader resources) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(resources, "resources");
        if (!Files.isRegularFile(file)) {
            return false;
        }
        return HoconConfig.load(file).mergeDefaults("config.conf", resources);
    }

    public record CrownRing(
            boolean enabled, Color colour, double radius, double height, int points, float size, Duration period) {

        public CrownRing {
            Objects.requireNonNull(colour, "colour");
            requirePositive("crown.ring.radius", radius);
            if (size <= 0f) {
                throw new IllegalArgumentException("crown.ring.size must be above zero, got: " + size);
            }
            if (points < 3) {
                throw new IllegalArgumentException("crown.ring.points must be at least 3, got: " + points);
            }
            requirePositive("crown.ring.period-ms", period);
        }
    }

    public record Outline(boolean enabled, Color colour, double spacing, Duration period) {

        public Outline {
            Objects.requireNonNull(colour, "colour");
            requirePositive("boundary.outline.spacing", spacing);
            requirePositive("boundary.outline.period-ms", period);
        }
    }

    public record Repel(boolean enabled, double strength, double upward) {

        public Repel {
            if (strength < 0d || upward < 0d) {
                throw new IllegalArgumentException("a repel strength must not be negative");
            }
        }
    }

    public record Stick(String material, int slot, int knockbackLevel) {

        public Stick {
            Objects.requireNonNull(material, "material");
            if (slot < 0 || slot > 8) {
                throw new IllegalArgumentException("stick.slot must be a hotbar slot from 0 to 8, got: " + slot);
            }
            if (knockbackLevel < 0) {
                throw new IllegalArgumentException("stick.knockback-level must not be negative");
            }
        }
    }

    public record Payout(List<MoneyGrant> money, List<String> commands) {

        public Payout {
            Objects.requireNonNull(money, "money");
            Objects.requireNonNull(commands, "commands");
            money = List.copyOf(money);
            commands = List.copyOf(commands);
        }

        public boolean isEmpty() {
            return money.isEmpty() && commands.isEmpty();
        }
    }

    public record RewardTable(Payout claim, Payout kill) {

        public RewardTable {
            Objects.requireNonNull(claim, "claim");
            Objects.requireNonNull(kill, "kill");
        }
    }

    public record Menus(int topSize) {

        private static final int LARGEST_WINDOW = 54;

        public Menus {
            if (topSize < 1) {
                throw new IllegalArgumentException("menu.top.size must be at least 1, got: " + topSize);
            }
            if (topSize > LARGEST_WINDOW) {
                throw new IllegalArgumentException("menu.top.size does not fit in any window, which holds "
                        + LARGEST_WINDOW + " at most, got: " + topSize);
            }
        }
    }

    public record Economy(Duration treasuryWait) {

        public Economy {
            Objects.requireNonNull(treasuryWait, "treasuryWait");
            if (treasuryWait.isZero() || treasuryWait.isNegative()) {
                throw new IllegalArgumentException("economy.treasury-wait-ms must be positive, got: " + treasuryWait);
            }
        }
    }

    public record Effects(
            List<String> crowned,
            List<String> dethroned,
            List<String> claimBlocked,
            List<String> knockedOff,
            List<String> fell,
            List<String> paid,
            List<String> joined,
            List<String> left) {

        public Effects {
            crowned = List.copyOf(Objects.requireNonNull(crowned, "crowned"));
            dethroned = List.copyOf(Objects.requireNonNull(dethroned, "dethroned"));
            claimBlocked = List.copyOf(Objects.requireNonNull(claimBlocked, "claimBlocked"));
            knockedOff = List.copyOf(Objects.requireNonNull(knockedOff, "knockedOff"));
            fell = List.copyOf(Objects.requireNonNull(fell, "fell"));
            paid = List.copyOf(Objects.requireNonNull(paid, "paid"));
            joined = List.copyOf(Objects.requireNonNull(joined, "joined"));
            left = List.copyOf(Objects.requireNonNull(left, "left"));
        }
    }

    public record Snapshot(
            LanguageSettings language,
            StorageSettings storage,
            Duration syncEvery,
            Economy economy,
            Duration claimCooldown,
            CrownRing ring,
            Outline outline,
            Repel repel,
            Stick stick,
            RewardTable rewards,
            Menus menus,
            Effects effects,
            BoardSettings leaderboard) {

        public Snapshot {
            Objects.requireNonNull(language, "language");
            Objects.requireNonNull(storage, "storage");
            Objects.requireNonNull(syncEvery, "syncEvery");
            Objects.requireNonNull(economy, "economy");
            Objects.requireNonNull(claimCooldown, "claimCooldown");
            Objects.requireNonNull(ring, "ring");
            Objects.requireNonNull(outline, "outline");
            Objects.requireNonNull(repel, "repel");
            Objects.requireNonNull(stick, "stick");
            Objects.requireNonNull(rewards, "rewards");
            Objects.requireNonNull(menus, "menus");
            Objects.requireNonNull(effects, "effects");
            Objects.requireNonNull(leaderboard, "leaderboard");
            if (claimCooldown.isNegative()) {
                throw new IllegalArgumentException("crown.claim-cooldown-ms must not be negative");
            }
        }
    }

    private final Path file;

    private volatile Snapshot current;

    public PluginSettings(Path file) {
        this.file = Objects.requireNonNull(file, "file");
        this.current = read();
    }

    public Snapshot current() {
        return current;
    }

    private final List<Runnable> afterReload = new ArrayList<>();

    public void afterReload(Runnable action) {
        afterReload.add(Objects.requireNonNull(action, "action"));
    }

    public void reload() {
        this.current = read();
        for (Runnable action : afterReload) {
            action.run();
        }
    }

    private Snapshot read() {
        HoconConfig config = HoconConfig.load(file);
        return new Snapshot(
                language(config),
                readStorage(config),
                DataSynchronizers.every(config, "storage"),
                new Economy(Duration.ofMillis(config.getLong("economy.treasury-wait-ms", 250L))),
                Duration.ofMillis(config.getLong("crown.claim-cooldown-ms", 1500L)),
                readRing(config),
                readOutline(config),
                readRepel(config),
                readStick(config),
                readRewards(config),
                readMenus(config),
                readEffects(config),
                BoardSettings.read(config, "leaderboard"));
    }

    private static StorageSettings readStorage(HoconConfig config) {
        return StorageSettings.read(config, "storage", "kotl.db", "uxmkotl_");
    }

    private static final String CROWN_SOUND = "[sound] entity.player.levelup 0.8 1.2";

    private static final String FALL_SOUND = "[sound] entity.villager.no 0.7 1.0";

    private static Effects readEffects(HoconConfig config) {
        return new Effects(
                readActions(
                        config,
                        "crowned",
                        List.of("[message] @crown.claimed", "[broadcast] @crown.announce", CROWN_SOUND)),
                readActions(config, "dethroned", List.of("[message] @crown.lost")),
                readActions(config, "claim-blocked", List.of("[message] @crown.blocked")),
                readActions(config, "knocked-off", List.of("[message] @kill.credited")),
                readActions(config, "fell", List.of("[message] @kill.died", FALL_SOUND)),
                readActions(config, "paid", List.of("[message] @reward.paid")),
                readActions(config, "joined", List.of("[message] @arena.joined")),
                readActions(config, "left", List.of("[message] @arena.left")));
    }

    private static List<String> readActions(HoconConfig config, String name, List<String> shipped) {
        if (config.nodeAt("effects", name).virtual()) {
            return shipped;
        }
        return List.copyOf(config.getList("effects." + name, String.class));
    }

    private static CrownRing readRing(HoconConfig config) {
        return new CrownRing(
                config.getBoolean("crown.ring.enabled", true),
                colour(config.getString("crown.ring.colour", "#FFD700"), "crown.ring.colour"),
                config.getDouble("crown.ring.radius", 0.32d),
                config.getDouble("crown.ring.height", 0.45d),
                config.getInt("crown.ring.points", 12),
                (float) config.getDouble("crown.ring.size", 0.7d),
                Duration.ofMillis(config.getLong("crown.ring.period-ms", 250L)));
    }

    private static Outline readOutline(HoconConfig config) {
        return new Outline(
                config.getBoolean("boundary.outline.enabled", true),
                colour(config.getString("boundary.outline.colour", "#38BDF8"), "boundary.outline.colour"),
                config.getDouble("boundary.outline.spacing", 1.5d),
                Duration.ofMillis(config.getLong("boundary.outline.period-ms", 1000L)));
    }

    private static Repel readRepel(HoconConfig config) {
        return new Repel(
                config.getBoolean("plate.repel.enabled", false),
                config.getDouble("plate.repel.strength", 0.6d),
                config.getDouble("plate.repel.upward", 0.35d));
    }

    private static Stick readStick(HoconConfig config) {
        return new Stick(
                config.getString("stick.material", "STICK").toUpperCase(Locale.ROOT),
                config.getInt("stick.slot", 0),
                config.getInt("stick.knockback-level", 2));
    }

    private static RewardTable readRewards(HoconConfig config) {
        return new RewardTable(
                new Payout(
                        RewardMoney.read(config.getList("rewards.claim.money", String.class), "rewards.claim.money"),
                        config.getList("rewards.claim.commands", String.class)),
                new Payout(
                        RewardMoney.read(config.getList("rewards.kill.money", String.class), "rewards.kill.money"),
                        config.getList("rewards.kill.commands", String.class)));
    }

    private static Menus readMenus(HoconConfig config) {
        return new Menus(config.getInt("menu.top.size", 10));
    }

    private static Color colour(String hex, String path) {
        String value = hex.startsWith("#") ? hex.substring(1) : hex;
        if (value.length() != 6) {
            throw new IllegalArgumentException(path + " must be a hex colour like #FFD700, got: " + hex);
        }
        try {
            return Color.fromRGB(Integer.parseInt(value, 16));
        } catch (NumberFormatException notHex) {
            throw new IllegalArgumentException(path + " must be a hex colour like #FFD700, got: " + hex, notHex);
        }
    }

    private static void requirePositive(String path, double value) {
        if (!(value > 0d)) {
            throw new IllegalArgumentException(path + " must be positive, got: " + value);
        }
    }

    private static void requirePositive(String path, Duration value) {
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(path + " must be positive, got: " + value);
        }
    }

    private static LanguageSettings language(HoconConfig config) {
        return new LanguageSettings(
                localeOf(config.getString("language.default", "en"), Locale.ENGLISH),
                config.getBoolean("language.follow-client", true),
                forcedLocale(config.getString("language.force", "")));
    }

    private static @Nullable Locale forcedLocale(String tag) {
        return tag.isBlank() ? null : localeOf(tag, Locale.ENGLISH);
    }

    private static Locale localeOf(String tag, Locale fallback) {
        Locale locale = Locale.forLanguageTag(tag.trim().replace('_', '-'));
        return locale.getLanguage().isEmpty() ? fallback : locale;
    }
}
