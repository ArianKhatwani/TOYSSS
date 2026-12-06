
package ru.diamondland.toys;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class ToyItemFactory {

    private final DiamondToysPlugin plugin;
    private final NamespacedKey toyKey;
    private final NamespacedKey signatureKey;
    private final String secret;

    public ToyItemFactory(DiamondToysPlugin plugin) {
        this.plugin = plugin;

        this.toyKey = new NamespacedKey(plugin, "toy_id");
        this.signatureKey = new NamespacedKey(plugin, "toy_signature");

        String configured = plugin.getConfig().getString("security.secret");

        if (configured == null || configured.isBlank()) {
            configured = UUID.randomUUID() + "-" + UUID.randomUUID();
            plugin.getConfig().set("security.secret", configured);
            plugin.saveConfig();
        }

        this.secret = configured;
    }

    private String sign(String id) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            mac.init(new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
            ));

            return HexFormat.of().formatHex(
                mac.doFinal(id.getBytes(StandardCharsets.UTF_8))
            );

        } catch (Exception ex) {
            throw new IllegalStateException("Cannot sign toy item", ex);
        }
    }

    public ItemStack create(ToyDefinition toy, int amount) {
        ItemStack item = new ItemStack(
            toy.baseMaterial(),
            Math.max(1, Math.min(64, amount))
        );

        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return item;
        }

        meta.setDisplayName(toy.rarity().color() + toy.name());

        meta.setItemModel(
            new NamespacedKey("diamondtoys", toy.id())
        );

        meta.setLore(List.of(
            ChatColor.GRAY + toy.description(),
            ChatColor.DARK_GRAY + "Редкость: "
                + toy.rarity().color()
                + toy.rarity().display(),
            ChatColor.YELLOW + "ПКМ — установить",
            ChatColor.GRAY + "DiamondToys"
        ));

        meta.getPersistentDataContainer().set(
            toyKey,
            PersistentDataType.STRING,
            toy.id()
        );

        meta.getPersistentDataContainer().set(
            signatureKey,
            PersistentDataType.STRING,
            sign(toy.id())
        );

        item.setItemMeta(meta);

        return item;
    }

    public String getToyId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }

        var pdc = item.getItemMeta().getPersistentDataContainer();

        String id = pdc.get(toyKey, PersistentDataType.STRING);
        String signature = pdc.get(signatureKey, PersistentDataType.STRING);

        if (id == null || signature == null) {
            return null;
        }

        String expectedSignature = sign(id);

        boolean valid = MessageDigest.isEqual(
            expectedSignature.getBytes(StandardCharsets.UTF_8),
            signature.getBytes(StandardCharsets.UTF_8)
        );

        return valid ? id : null;
    }

    public boolean isToy(ItemStack item) {
        String id = getToyId(item);

        if (id == null) {
            return false;
        }

        return plugin.getRegistry().get(id) != null;
    }

    public void removeOne(Player player, EquipmentSlot hand) {
        ItemStack stack;

        if (hand == EquipmentSlot.OFF_HAND) {
            stack = player.getInventory().getItemInOffHand();
        } else {
            stack = player.getInventory().getItemInMainHand();
        }

        if (stack == null || stack.getType().isAir()) {
            return;
        }

        if (stack.getAmount() <= 1) {
            stack.setAmount(0);
        } else {
            stack.setAmount(stack.getAmount() - 1);
        }

        if (hand == EquipmentSlot.OFF_HAND) {
            player.getInventory().setItemInOffHand(stack);
        } else {
            player.getInventory().setItemInMainHand(stack);
        }
    }
}
