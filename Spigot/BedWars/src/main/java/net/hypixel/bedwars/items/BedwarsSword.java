package net.hypixel.bedwars.items;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

@Getter
@AllArgsConstructor
public enum BedwarsSword {

    WOOD(new ItemBuilder(Material.WOOD_SWORD).setUnbreakable(true).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(), BedwarsResource.IRON, 0),
    STONE(new ItemBuilder(Material.STONE_SWORD).setUnbreakable(true).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(), BedwarsResource.IRON, 10),
    IRON(new ItemBuilder(Material.IRON_SWORD).setUnbreakable(true).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(), BedwarsResource.GOLD, 7),
    DIAMOND(new ItemBuilder(Material.DIAMOND_SWORD).setUnbreakable(true).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(), BedwarsResource.EMERALD, 4);

    private final ItemStack item;
    private final BedwarsResource res;
    private final int cost;
}
