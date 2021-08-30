package net.hypixel.util.ugmenus;

import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.menus.InvInfo;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MenuManager {
    public static final MenuManager instance = new MenuManager();

    private MenuManager() {
        EventSubscriptions.instance.subscribe(this, MenuManager.class);
    }

    @EventSubscription
    public void handleClose(InventoryCloseEvent event) {
        Inventory closedInv = event.getInventory();
        if (closedInv.getHolder() instanceof MenuHolder) {
            Menu menu = ((MenuHolder) closedInv.getHolder()).getMenu();
            menu.onClose(event);
        }
    }

    @EventSubscription
    public void onClick(InventoryClickEvent event) {
        Inventory inv = event.getWhoClicked().getOpenInventory().getTopInventory();
        if (inv.getHolder() instanceof MenuHolder) {
            Menu menu = ((MenuHolder) inv.getHolder()).getMenu();
            menu.handleClick(event);
        }
    }

    @EventSubscription
    public void onDrag(InventoryDragEvent event) {
        Inventory inv = event.getView().getTopInventory();
        if (inv.getHolder() instanceof MenuHolder) {
            Menu menu = ((MenuHolder) inv.getHolder()).getMenu();
            menu.handleDrag(event);
        }
    }
}
