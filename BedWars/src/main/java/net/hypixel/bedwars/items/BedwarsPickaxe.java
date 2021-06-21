package net.hypixel.bedwars.items;

import lombok.Getter;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

public enum BedwarsPickaxe {
    NONE(null),
    WOOD(new ItemBuilder(Material.WOOD_PICKAXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 1).setUnbreakable(true).build()),
    IRON(new ItemBuilder(Material.IRON_PICKAXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 1).setUnbreakable(true).build());

    @Getter
    private final ItemStack item;
    BedwarsPickaxe(ItemStack stack) {
        this.item = stack;
    }
}
