package net.hypixel.bedwars.items;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.bedwars.Bedwars;
import org.bukkit.Material;

/**
 * Armor tiers
 *
 * Note: Only Leggins and Boots are needed since helmet and chestplate do not change
 */
@Getter
@AllArgsConstructor
public enum BedwarsArmor {
    LEATHER(Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS, BedwarsResource.IRON, 0),
    CHAIN(Material.CHAINMAIL_LEGGINGS, Material.CHAINMAIL_BOOTS, BedwarsResource.IRON, 40),
    IRON(Material.IRON_LEGGINGS, Material.IRON_BOOTS, BedwarsResource.GOLD, 12),
    DIAMOND(Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS, BedwarsResource.EMERALD, 6);

    private Material leggings;
    private Material boots;
    private BedwarsResource res;
    private int cost;
}
