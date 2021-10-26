package net.hypixel.bedwars.shop.elements;

import lombok.AllArgsConstructor;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.bedwars.shop.ShopElement;
import net.hypixel.bedwars.shop.ShopItemData;
import net.hypixel.bedwars.shop.ShopResult;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.items.ItemUtils;
import org.bukkit.Material;

@AllArgsConstructor
public class TeamColoredShopElement implements ShopElement {
    public final String name;
    public final String displayName;
    public final Material material;
    public final int amount;

    public final String description;

    public final BedwarsResource costResource;
    public final int cost;

    @Override
    public ShopItemData getData(BedwarsPlayer player) {
        ShopResult res = new ShopResult(true, "", "");
        if (player.getPlayer().getInventory().firstEmpty() == -1) {
            res = new ShopResult(false, "&cInventory Full!", "&cPurchase Failed! Your inventory is full!");
        }
        return new ShopItemData(player, new ItemBuilder(material, amount).setName(name).build(),
                description, res, costResource, cost,
                () -> player.getPlayer().getInventory().addItem(new ItemBuilder(ItemUtils.getStained(material), amount, player.getTeam().getTeamColor().getDyeColor().getWoolData())
                        .setName(displayName)
                        .build()));
    }
}
