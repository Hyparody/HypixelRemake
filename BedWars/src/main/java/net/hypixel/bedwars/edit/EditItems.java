package net.hypixel.bedwars.edit;

import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class EditItems {
    public static ItemStack createNPCPlacer(){
        return new ItemBuilder(Material.SKULL)
                .setName("§a§Place an NPC §7§o(Right Click on block)")
                .build();
    }
}
