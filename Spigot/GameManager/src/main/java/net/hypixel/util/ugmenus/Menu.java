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
import java.util.List;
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

    public void onClose(InventoryCloseEvent event) {
    }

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

        if (player.getOpenInventory() != null)
            MenuManager.instance.handleClose(new InventoryCloseEvent(player.getOpenInventory()));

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

    protected MenuElement setElement(int slot, MenuElement element) {
        elements.put(slot, element);
        return element;
    }

    protected void setRow(int row, MenuElement element) {
        for (int i = row * 9; i < (row + 1) * 9; i++) {
            setElement(i, element);
        }
    }

    public void fillRect(int startRow, int startColumn, int endRow, int endColumn, List<MenuElement> elementList) {
        //Reordering
        int min = Math.min(startColumn, endColumn);
        int max = Math.max(startColumn, endColumn);
        startColumn = min;
        endColumn = max;

        min = Math.min(startRow, endRow);
        max = Math.max(startRow, endRow);
        startRow = min;
        endRow = max;

        //Place elements
        int element = 0;
        int endIndex = endRow * 9 + endColumn;
        for (int index = startRow * 9 + startColumn; index <= endIndex; index++) {
            int col = index % 9;
            if (col > endColumn) { //End of column
                index += 9 - (endColumn - startColumn + 1); //Skip to next row
            }

            if (element >= elementList.size())
                break;

            setElement(index, elementList.get(element++));
        }
    }

    public void evenlyDistribute(int row, MenuElement... elements) {
        int size = elements.length;
        if (size == 0)
            return;

        if (size <= Math.ceil((9 * 2) / 2d)) {
            int fromMiddle = size - 1;
            int i1 = 0;
            for (int i = 4 - fromMiddle; i < 9 && i1 < size; i += 2) {
                this.setElement(row * 9 + i, elements[i1]);
                i1++;
            }
        } else {
            for (int i = 0; i < 9 && i < size; i++) {
                this.setElement(row * 9 + i, elements[i]);
            }
        }
    }

    protected void setTitle(String title) {
        this.title = title;
    }

    protected void reopen() {
        MenuManager.instance.reopen(this);
    }
}
