package net.hypixel.bedwars.shop;

import lombok.AllArgsConstructor;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.items.ItemUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor
public class TeamColoredShopElement implements ShopElement {
    private String name;
    private final Material material;
    private final int amount;

    private final String description;

    private final BedwarsResource costResource;
    private final int cost;

    @Override
    public ShopItemData getData(BedwarsPlayer player) {
        return new ShopItemData(player, new ItemStack(material, amount),
                description, new ShopResult(true, "", ""), costResource, cost,
                () -> player.getPlayer().getInventory().addItem(new ItemBuilder(ItemUtils.getStained(material), amount, player.getTeam().getTeamColor().getDyeColor().getWoolData())
                        .setName(name)
                        .build()));
    }
}
