package net.hypixel.bedwars.shop.elements;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.bedwars.shop.ShopElement;
import net.hypixel.bedwars.shop.ShopItemData;
import net.hypixel.bedwars.shop.ShopResult;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;
import java.util.function.Function;

public class PermanentItemElement implements ShopElement {

    private ItemStack stack;
    private String description;
    private BedwarsResource resource;
    private int cost;
    private Consumer<BedwarsPlayer> applier;
    private Function<BedwarsPlayer, ShopResult> condition;

    public PermanentItemElement(ItemStack stack, String description, BedwarsResource resource, int cost, Consumer<BedwarsPlayer> applier, Function<BedwarsPlayer, ShopResult> condition) {
        this.stack = stack;
        this.description = description;
        this.resource = resource;
        this.cost = cost;
        this.applier = applier;
        this.condition = condition;
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription
    private void onDrop(PlayerDropItemEvent event) {
        if(stack.isSimilar(event.getItemDrop().getItemStack()))
            event.setCancelled(true);
    }

    @Override
    public ShopItemData getData(BedwarsPlayer player) {
        return new ShopItemData(player, stack, description, condition.apply(player), resource, cost, () -> applier.accept(player));
    }
}
