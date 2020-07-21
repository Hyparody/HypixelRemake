package net.hypixel.bedwars.items;

import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class PlayerArmor {
    public static ItemStack[] createArmor(int color) {
        return new ItemStack[]{
                new ItemBuilder(Material.LEATHER_HELMET)
                        .setName("Helmet")
                        .setLeatherColour(color)
                        .build(),
                new ItemBuilder(Material.LEATHER_CHESTPLATE)
                        .setName("Chestplate")
                        .setLeatherColour(color)
                        .build(),
                new ItemBuilder(Material.LEATHER_LEGGINGS)
                        .setName("Leggings")
                        .setLeatherColour(color)
                        .build(),
                new ItemBuilder(Material.LEATHER_BOOTS)
                        .setName("Boots")
                        .setLeatherColour(color)
                        .build()
        };
    }
}
