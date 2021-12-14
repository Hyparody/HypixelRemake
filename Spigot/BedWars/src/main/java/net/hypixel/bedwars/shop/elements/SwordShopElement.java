package net.hypixel.bedwars.shop.elements;

import lombok.AllArgsConstructor;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsSword;
import net.hypixel.bedwars.shop.HotbarSettings;
import net.hypixel.bedwars.shop.ShopElement;
import net.hypixel.bedwars.shop.ShopItemData;
import net.hypixel.bedwars.shop.ShopResult;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor
public class SwordShopElement implements ShopElement {
    public final BedwarsSword type;

    @Override
    public ShopItemData getData(BedwarsPlayer player) {
        ShopResult res = new ShopResult(true, "", "");
        if (player.getPlayer().getInventory().firstEmpty() == -1) {
            res = new ShopResult(false, "&cInventory Full!", "&cPurchase Failed! Your inventory is full!");
        }
        return new ShopItemData(player, type.getItem(), "", res, type.getRes(), type.getCost(), type.getCost(),
                () -> {
                    ItemStack[] contents = player.getPlayer().getInventory().getStorageContents();
                    for (int i = 0; i < contents.length; i++) {
                        if (contents[i] == null) continue;
                        if (contents[i].getType() == Material.WOOD_SWORD) {
                            contents[i] = type.getItem();
                            player.getPlayer().getInventory().setStorageContents(contents);
                            return;
                        }
                    }
                    new HotbarSettings(player).addItem(player.getPlayer(), type.getItem());
                });
    }
}
