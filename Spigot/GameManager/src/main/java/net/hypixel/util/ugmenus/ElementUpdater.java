package net.hypixel.util.ugmenus;

import net.hypixel.util.items.ItemUtils;
import org.bukkit.inventory.ItemStack;

public abstract class ElementUpdater {
    protected MenuElement element;

    public abstract void update();

    protected void setName(String str) {
        ItemUtils.setName(element.getItem(), str);
    }

    protected void set(ItemStack item) {
        ItemUtils.updateToMatch(element.getItem(), item);
    }
}
