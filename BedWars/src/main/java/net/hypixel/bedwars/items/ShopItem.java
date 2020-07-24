package net.hypixel.bedwars.items;

import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class ShopItem {
    public static final ItemStack FIREBALL = new ItemBuilder(Material.FIREBALL)
            .setName("Fireball")
            .addNBT("type", "fireball")
            .build();
}
