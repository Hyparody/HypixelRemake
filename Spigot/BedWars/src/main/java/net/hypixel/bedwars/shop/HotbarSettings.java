package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.items.InvUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class HotbarSettings {
    public ShopCategory[] hotbarSettings;

    public HotbarSettings(BedwarsPlayer bpl) {
        this.hotbarSettings = new ShopCategory[9];
        String[] set = bpl.getHotbarFavorites();
        for (int i = 0; i < 9; i++) {
            if (set[i].equals("null")) continue;
            hotbarSettings[i] = ShopCategory.valueOf(set[i].toUpperCase());
        }
    }

    public int getSlot(ItemStack[] inv, ShopCategory cat, ItemStack item) {
        for (int i = 0; i < hotbarSettings.length; i++) {
            if (hotbarSettings[i] != cat) continue;
            if (inv[i] == null || inv[i].getType() == Material.AIR ||
                    (inv[i].isSimilar(item) && inv[i].getAmount() + item.getAmount() < item.getMaxStackSize()))
                return i;
            ShopCategory itCat = ShopCategory.lookup(inv[i].getType());
            if (itCat != cat) return i;
        }
        return -1;
    }

    public void addItem(Player player, ItemStack item) {
        ShopCategory cat = ShopCategory.lookup(item.getType());
        int slot = getSlot(player.getInventory().getContents(), cat, item);
        if (slot != -1) {
            InvUtils.replaceItem(player, slot, item);
        } else {
            player.getInventory().addItem(item);
        }
    }

    public void save(BedwarsPlayer player) {
        String[] strs = new String[9];
        for (int i = 0; i < 9; i++) {
            if (hotbarSettings[i] == null) strs[i] = "null";
            else strs[i] = hotbarSettings[i].name();
        }
        player.setHotbarFavorites(strs);
    }
}
