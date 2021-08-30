package net.hypixel.util.ugmenus;

import lombok.Getter;
import org.bukkit.inventory.ItemStack;

@Getter
public class MenuElement {
    private ClickHandlerSet handler;
    private ItemStack item;

    public MenuElement(ItemStack item) {
        this.item = item;

        this.handler = new ClickHandlerSet();
    }
}
