package net.hypixel.util.ugmenus;

import lombok.Getter;
import org.bukkit.event.inventory.InventoryClickEvent;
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

    public MenuElement leftClick(Consumer<InventoryClickEvent> handler) {
        this.handler.leftClick(handler);
        return this;
    }
    public MenuElement setClickHandler(Consumer<InventoryClickEvent> handler) {
        this.handler.defaultHandler(handler);
        return this;
    }
}
