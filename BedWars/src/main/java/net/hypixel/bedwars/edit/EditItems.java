package net.hypixel.bedwars.edit;

import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class EditItems {
    public static ItemStack createNPCPlacer(){
        return new ItemBuilder(Material.STONE)
                .setName("§a§lPlace an NPC §7§o(Right Click on block)")
                .addNBT("editItem", "npc")
                .build();
    }
}
