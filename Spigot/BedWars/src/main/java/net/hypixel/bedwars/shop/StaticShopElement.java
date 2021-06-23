package net.hypixel.bedwars.shop;

import lombok.AllArgsConstructor;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.gamemanager.game.Result;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor
public class StaticShopElement implements ShopElement {

    private ItemStack item;
    private String description;
    private BedwarsResource resource;
    private int cost;

    @Override
    public ShopItemData getData(BedwarsPlayer player) {
        return new ShopItemData(player, item, description, new Result(true, ""), resource, cost,
                () -> player.getPlayer().getInventory().addItem(item));
    }
}
