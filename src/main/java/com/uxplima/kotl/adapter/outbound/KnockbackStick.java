package com.uxplima.kotl.adapter.outbound;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import com.uxplima.kotl.application.message.Keys;
import com.uxplima.uxmlib.item.HeldItems;
import com.uxplima.uxmlib.item.ItemBuilder;
import com.uxplima.uxmlib.item.Items;
import com.uxplima.uxmlib.item.Pdc;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

public final class KnockbackStick {

    private static final NamespacedKey MARK = Objects.requireNonNull(NamespacedKey.fromString("uxmkotl:stick"));

    private static final int HOTBAR_SIZE = 9;

    private final PluginSettings settings;
    private final Messages messages;

    public KnockbackStick(PluginSettings settings, Messages messages) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    public void give(Player player) {
        Objects.requireNonNull(player, "player");
        PlayerInventory inventory = player.getInventory();
        int slot = HeldItems.place(inventory, settings.current().stick().slot(), build(player), this::isStick);
        if (slot >= 0 && slot < HOTBAR_SIZE) {
            inventory.setHeldItemSlot(slot);
        }
    }

    public boolean isStick(ItemStack item) {
        Objects.requireNonNull(item, "item");
        return Pdc.read(item).has(MARK, PersistentDataType.BYTE);
    }

    public ItemStack build(Player player) {
        Objects.requireNonNull(player, "player");
        PluginSettings.Stick stick = settings.current().stick();
        ItemBuilder builder = ItemBuilder.of(material(stick.material()))
                .name(messages.render(player, Keys.STICK_NAME))
                .lore(List.of(messages.render(player, Keys.STICK_LORE)));
        if (stick.knockbackLevel() > 0) {
            builder.enchant(Enchantment.KNOCKBACK, stick.knockbackLevel());
        }
        ItemStack item = builder.build();
        Items.editPdc(item, pdc -> pdc.set(MARK, PersistentDataType.BYTE, (byte) 1));
        return item;
    }

    public ItemStack worded(ItemStack real, Locale locale, @Nullable String viewerName) {
        Objects.requireNonNull(real, "real");
        Objects.requireNonNull(locale, "locale");
        ItemMeta drawn = ItemBuilder.of(real.getType())
                .name(messages.render(locale, viewerName, Keys.STICK_NAME))
                .lore(List.of(messages.render(locale, viewerName, Keys.STICK_LORE)))
                .build()
                .getItemMeta();
        ItemStack shown = real.clone();
        shown.editMeta(meta -> {
            meta.displayName(drawn.displayName());
            meta.lore(drawn.lore());
        });
        return shown;
    }

    private static Material material(String name) {
        Material matched = Material.matchMaterial(name);
        return matched == null ? Material.STICK : matched;
    }
}
