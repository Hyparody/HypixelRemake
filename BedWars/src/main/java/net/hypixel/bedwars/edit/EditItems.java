package net.hypixel.bedwars.edit;

import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class EditItems {
    public static ItemStack createPlaceFeatures(){
        return new ItemBuilder(Material.STONE)
                .setName("§a§lPlace a Feature §7§o(Right Click on block)")
                .addNBT("editItem", "features")
                .build();
    }
}
