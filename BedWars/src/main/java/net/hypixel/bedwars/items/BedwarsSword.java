package net.hypixel.bedwars.items;

import lombok.Getter;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

public enum BedwarsSword {

    WOOD(new ItemBuilder(Material.WOOD_SWORD).setUnbreakable(true).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build()),
    STONE(new ItemBuilder(Material.STONE_SWORD).setUnbreakable(true).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build()),
    IRON(new ItemBuilder(Material.IRON_SWORD).setUnbreakable(true).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build());

    @Getter
    private final ItemStack item;
    BedwarsSword(org.bukkit.inventory.ItemStack stack) {
        this.item = stack;
    }
}
