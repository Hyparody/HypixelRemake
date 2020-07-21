package net.hypixel.bedwars.items;

import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;

public class LeaveLobbyItem {
    public static ItemStack create() {
        return new ItemBuilder(Material.RED_BED)
                .setName("§c§lReturn to Lobby §7(Right Click)")
                .addLore(
                        "§7Right-click to leave to the lobby!"
                )
                .build();
    }
}
