package net.hypixel.util.ugmenus;

import org.bukkit.event.inventory.DragType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class MenuHandlerHolder {
    private static final Consumer<InventoryDragEvent> defaultDragHandler = e -> e.setCancelled(true);

    private ClickHandlerSet clickHandler;
    private ClickHandlerSet ownClickHandler;

    private Consumer<InventoryDragEvent> dragHandler;
    private Consumer<InventoryDragEvent> ownDragHandler;

    public void handleClick(InventoryClickEvent event) {
        Inventory clicked = event.getClickedInventory();
        InventoryView view = event.getWhoClicked().getOpenInventory();
        if (clicked == null || clicked.equals(view.getTopInventory())) {
            clickHandler.handle(event);
        } else if (clicked.equals(view.getBottomInventory())) {
            ownClickHandler.handle(event);
        }
    }

    /**
     * Called when an item is dragged in an inventory.
     *
     * @param event The event.
     */
    public void handleDrag(InventoryDragEvent event) {
        InventoryView view = event.getView();
        Inventory top = view.getTopInventory();
        Inventory bottom = view.getBottomInventory();

        int topSize = top.getSize();

        Map<Integer, ItemStack> itemsTop = new HashMap<>();
        Map<Integer, ItemStack> itemsBottom = new HashMap<>();

        for (Map.Entry<Integer, ItemStack> ent : event.getNewItems().entrySet()) {
            if (ent.getKey() < topSize) {
                itemsTop.put(ent.getKey(), ent.getValue());
            } else {
                itemsBottom.put(ent.getKey() - topSize, ent.getValue());
            }
        }

        InventoryDragEvent ev = new InventoryDragEvent(
                view,
                event.getCursor(),
                event.getOldCursor(),
                event.getType() == DragType.SINGLE,
                itemsTop
        );
        InventoryDragEvent ev2 = new InventoryDragEvent(
                view,
                event.getCursor(),
                event.getOldCursor(),
                event.getType() == DragType.SINGLE,
                itemsBottom
        );
        if (!itemsTop.isEmpty()) dragHandler.accept(ev);
        if (!itemsBottom.isEmpty()) ownDragHandler.accept(ev2);

        if (ev.isCancelled() || ev2.isCancelled()) event.setCancelled(true);
    }
}
