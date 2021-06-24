package net.hypixel.bedwars.shop;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.gamemanager.game.Result;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor
@Getter
public class ShopItemData {
    private final String name;
    private final BedwarsPlayer player;
    private final ItemStack item;
    private final String description;
    private final Result buyable;
    private final BedwarsResource resource;
    private final int cost;
    private final Runnable buyCallback;
}
