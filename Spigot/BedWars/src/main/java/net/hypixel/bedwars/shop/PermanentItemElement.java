package net.hypixel.bedwars.shop;

import lombok.AllArgsConstructor;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;
import java.util.function.Function;

@AllArgsConstructor
public class PermanentItemElement implements ShopElement {

    private ItemStack stack;
    private String description;
    private BedwarsResource resource;
    private int cost;
    private Consumer<BedwarsPlayer> applier;
    private Function<BedwarsPlayer, ShopResult> condition;


    @Override
    public ShopItemData getData(BedwarsPlayer player) {
        return new ShopItemData(player, stack, description, condition.apply(player), resource, cost, () -> applier.accept(player));
    }
}
