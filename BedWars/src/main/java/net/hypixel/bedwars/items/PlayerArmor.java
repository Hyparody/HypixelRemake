package net.hypixel.bedwars.items;

import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class PlayerArmor {
    public static ItemStack createChestplate(){
        return new ItemBuilder(Material.LEATHER_CHESTPLATE)
                .setName("Chestplate")
                .setLeatherColour()
                .build();
    }
}
