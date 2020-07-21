package net.hypixel.bedwars.items;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;

public class LeaveLobbyItem {
    public static ItemStack LobbyLeaveItem(){
        ItemStack item = new ItemStack(Material.BED);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§c§lReturn to Lobby §7(Right Click)");
        ArrayList<String> lore = new ArrayList<>();
        lore.add("&7Right-click to leave to the lobby!");
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }
}
