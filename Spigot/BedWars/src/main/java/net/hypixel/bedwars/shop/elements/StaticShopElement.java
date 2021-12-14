package net.hypixel.bedwars.shop.elements;

import lombok.AllArgsConstructor;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.bedwars.shop.HotbarSettings;
import net.hypixel.bedwars.shop.ShopElement;
import net.hypixel.bedwars.shop.ShopItemData;
import net.hypixel.bedwars.shop.ShopResult;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor
public class StaticShopElement implements ShopElement {
    public ItemStack item;
    public String description;
    public BedwarsResource resource;
    public int eightTeamsCost;
    public int fourTeamsCost;

    @Override
    public ShopItemData getData(BedwarsPlayer player) {
        ShopResult res = new ShopResult(true, "", "");
        if (player.getPlayer().getInventory().firstEmpty() == -1) {
            res = new ShopResult(false, "&cInventory Full!", "&cPurchase Failed! Your inventory is full!");
        }
        return new ShopItemData(player, item, description, res, resource, eightTeamsCost, fourTeamsCost,
                () -> new HotbarSettings(player).addItem(player.getPlayer(), item));
    }
}
