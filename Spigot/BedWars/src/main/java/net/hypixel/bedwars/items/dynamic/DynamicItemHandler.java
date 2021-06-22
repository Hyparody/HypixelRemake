package net.hypixel.bedwars.items.dynamic;

import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.inventory.ItemStack;

public abstract class DynamicItemHandler {

    private ItemStack item;

    public DynamicItemHandler(ItemStack item) {
        this.item = item;
        EventSubscriptions.instance.subscribe(this);
    }

    public ItemStack getItem() {
        return item;
    }

    public boolean matches(ItemStack stack) {
        return item.isSimilar(stack);
    }
}
