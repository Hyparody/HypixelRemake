package net.hypixel.util.ugmenus;

import net.hypixel.util.TextUtils;
import net.hypixel.util.tasks.Synchronizer;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;

public abstract class Menu {
    private MenuHandlerHolder handler = new MenuHandlerHolder();

    private String title;
    private int rows;
    private Map<Integer, MenuElement> elements = new HashMap<>();

    public Menu(String title, int rows) {
        this.title = title;
        this.rows = rows;
    }

    public abstract void setup(HumanEntity player);
    public void onClose(InventoryCloseEvent event) {}

    public Inventory createInventory() {
        Inventory inv = Bukkit.createInventory(new MenuHolder(this), rows * 9, TextUtils.color(title));
        for (int i = 0; i < rows * 9; i++) {
            MenuElement e = elements.get(i);
            if (e == null) {
                continue;
            }
            inv.setItem(i, e.getItem());
        }
        return inv;
    }

    public void open(HumanEntity player) {
        if (player == null) return;

        if (player.getOpenInventory() != null) MenuManager.instance.handleClose(new InventoryCloseEvent(player.getOpenInventory()));

        setup(player);

        Inventory inv = createInventory();
        Synchronizer.synchronize(() -> player.openInventory(inv));
    }

    public void handleClick(InventoryClickEvent event) {
        Inventory clicked = event.getClickedInventory();

        if (clicked == null) {
            handler.handleClick(event);
            return;
        }

        int slot = event.getSlot();
        if (clicked.equals(event.getWhoClicked().getOpenInventory().getTopInventory()) && elements.containsKey(slot)) {
            elements.get(slot).getHandler().handle(event);
        } else {
            handler.handleClick(event);
        }
    }

    public void handleDrag(InventoryDragEvent event) {
        handler.handleDrag(event);
    }

    protected void setElement(int slot, MenuElement element) {
        elements.put(slot, element);
    }

    protected void setTitle(String title) {
        this.title = title;
    }

    protected void reopen() {
        MenuManager.instance.reopen(this);
    }
}
