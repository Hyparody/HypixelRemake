package net.hypixel.bedwars.items;

import lombok.Getter;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

public enum BedwarsAxe {
    NONE(null),
    STONE(new ItemBuilder(Material.STONE_AXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 1).setUnbreakable(true).build()),
    IRON(new ItemBuilder(Material.IRON_AXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 1).setUnbreakable(true).build());

    @Getter
    private final ItemStack item;
    BedwarsAxe(ItemStack stack) {
        this.item = stack;
    }
}
