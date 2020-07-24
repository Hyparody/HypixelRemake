package net.hypixel.bedwars.items;

import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class LeaveLobbyItem {
    public static ItemStack create() {
        return new ItemBuilder(Material.BED)
                .setName("§c§lReturn to Lobby §7(Right Click)")
                .addLore(
                        "§7Right-click to leave to the lobby!"
                )
                .addNBT("type", "lobbyleave")
                .build();
    }
}
