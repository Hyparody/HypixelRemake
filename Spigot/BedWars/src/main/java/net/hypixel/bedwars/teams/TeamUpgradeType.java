package net.hypixel.bedwars.teams;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.items.InvUtils;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.function.BiConsumer;

@AllArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public enum TeamUpgradeType {
    SHARPNESS(1, new int[]{4}, new ItemBuilder(Material.IRON_SWORD).setName("Sharpened Swords").addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(),
            "Your team permanently gains\nSharpness I on all swords and axes!",
            (p, lvl) -> InvUtils.enchantPossible(p.getPlayer(), Enchantment.DAMAGE_ALL, lvl)),
    PROTECTION(4, new int[]{4, 8, 12, 16}, new ItemBuilder(Material.IRON_CHESTPLATE).setName("Hardened Armor").addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(),
            "Your team permanently gains\nProtection on all armor pieces!",
            (p, lvl) -> InvUtils.enchantPossible(p.getPlayer(), Enchantment.PROTECTION_ENVIRONMENTAL, lvl)),
    HASTE(2, new int[]{4, 8}, new ItemBuilder(Material.GOLD_PICKAXE).setName("Maniac Miner").addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(),
            "All players on your team\npermanently gain Haste.",
            (p, lvl) -> {
                p.getPlayer().removePotionEffect(PotionEffectType.FAST_DIGGING);
                p.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, 20 * 3, lvl - 1, false, false));
            });

    private int max;
    private int[] costs;
    private ItemStack icon;
    private String description;
    private BiConsumer<BedwarsPlayer, Integer> applier;
}
