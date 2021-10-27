package net.hypixel.util.ugmenus;

import lombok.Getter;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;

@Getter
public class MenuElement {
    private ClickHandlerSet handler;
    private ItemStack item;

    public MenuElement(ItemStack item) {
        this.item = item;

        this.handler = new ClickHandlerSet();
    }

    /**
     * Sets the handler for left clicks.
     *
     * @param handler The handler.
     * @return This MenuElement.
     */
    public MenuElement leftClick(Consumer<InventoryClickEvent> handler) {
        this.handler.leftClick(handler);
        return this;
    }

    /**
     * Sets the handler for all clicks.
     *
     * @param handler The handler.
     * @return This MenuElement.
     */
    public MenuElement setClickHandler(Consumer<InventoryClickEvent> handler) {
        this.handler.defaultHandler(handler);
        return this;
    }
}
