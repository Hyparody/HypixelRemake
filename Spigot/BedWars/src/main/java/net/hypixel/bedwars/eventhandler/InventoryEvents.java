package net.hypixel.bedwars.eventhandler;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

public class InventoryEvents {
    private Bedwars parent;

    public InventoryEvents(Bedwars parent) {
        this.parent = parent;
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription
    private void onClick(InventoryClickEvent e) {
        if (e.getSlotType() == InventoryType.SlotType.ARMOR) {
            e.setCancelled(true);
        }
    }

    //Prevent wooden swords from being moved into other inventories
    @EventSubscription
    private void onMove2(InventoryDragEvent event) {
        if (event.getOldCursor() != null && event.getOldCursor().getType() == Material.WOOD_SWORD) {
            for (Integer rawSlot : event.getRawSlots()) {
                if (rawSlot < event.getView().getTopInventory().getSize()) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }

    @EventSubscription
    private void onMove(InventoryClickEvent event) {
        if (event.getCursor() != null && event.getCursor().getType() == Material.WOOD_SWORD &&
                event.getClickedInventory() != null &&
                !event.getClickedInventory().equals(event.getWhoClicked().getInventory())) {
            event.setCancelled(true);
        }
        if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY && event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.WOOD_SWORD) {
            event.setCancelled(true);
        }
        if ((event.getAction() == InventoryAction.HOTBAR_SWAP
                || event.getAction() == InventoryAction.HOTBAR_MOVE_AND_READD) &&
                event.getClickedInventory() != null &&
                !event.getClickedInventory().equals(event.getWhoClicked().getInventory())) {
            ItemStack s = event.getWhoClicked().getInventory().getItem(event.getHotbarButton());
            if (s != null && s.getType() == Material.WOOD_SWORD) {
                event.setCancelled(true);
            }
        }
    }

    @EventSubscription
    public void onDrop(PlayerDropItemEvent ev) {
        if (ev.getItemDrop().getItemStack().getType() == Material.WOOD_SWORD)
            ev.setCancelled(true);
    }
}
