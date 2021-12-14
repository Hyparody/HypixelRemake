package net.hypixel.bedwars.shop.elements;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.bedwars.shop.ShopElement;
import net.hypixel.bedwars.shop.ShopItemData;
import net.hypixel.bedwars.shop.ShopResult;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;
import java.util.function.Function;

public class PermanentItemElement implements ShopElement {
    public final ItemStack stack;
    public final String description;
    public final BedwarsResource resource;
    public final int eightTeamsCost;
    public final int fourTeamsCost;
    public final Consumer<BedwarsPlayer> applier;
    public final Function<BedwarsPlayer, ShopResult> condition;

    public PermanentItemElement(ItemStack stack, String description, BedwarsResource resource, int eightTeamsCost, int fourTeamsCost, Consumer<BedwarsPlayer> applier, Function<BedwarsPlayer, ShopResult> condition) {
        this.stack = stack;
        this.description = description;
        this.resource = resource;
        this.eightTeamsCost = eightTeamsCost;
        this.fourTeamsCost = fourTeamsCost;
        this.applier = applier;
        this.condition = condition;
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription
    private void onDrop(PlayerDropItemEvent event) {
        if (stack.isSimilar(event.getItemDrop().getItemStack()))
            event.setCancelled(true);
    }

    @EventSubscription
    private void onMove2(InventoryDragEvent event) {
        if(stack.isSimilar(event.getOldCursor())) {
            for (Integer rawSlot : event.getRawSlots()) {
                if(rawSlot < event.getView().getTopInventory().getSize()) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }

    @EventSubscription
    private void onMove(InventoryClickEvent event) {
        if (stack.isSimilar(event.getCursor()) &&
                event.getClickedInventory() != null &&
                !event.getClickedInventory().equals(event.getWhoClicked().getInventory())) {
            event.setCancelled(true);
        }
        if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY && stack.isSimilar(event.getCurrentItem())) {
            event.setCancelled(true);
        }
        if ((event.getAction() == InventoryAction.HOTBAR_SWAP
                || event.getAction() == InventoryAction.HOTBAR_MOVE_AND_READD) &&
                event.getClickedInventory() != null &&
                !event.getClickedInventory().equals(event.getWhoClicked().getInventory())) {
            if (stack.isSimilar(event.getWhoClicked().getInventory().getItem(event.getHotbarButton()))) {
                event.setCancelled(true);
            }
        }
    }

    @Override
    public ShopItemData getData(BedwarsPlayer player) {
        return new ShopItemData(player, stack, description, condition.apply(player), resource, eightTeamsCost, fourTeamsCost, () -> applier.accept(player));
    }
}
