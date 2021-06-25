package net.hypixel.bedwars.items.dynamic;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.inventory.ItemStack;

public abstract class DynamicItemHandler {

    public ItemStack item;
    public Bedwars game;

    public DynamicItemHandler(ItemStack item) {
        this.item = item;
        EventSubscriptions.instance.subscribe(this);
    }

    public ItemStack getItem() {
        return item;
    }

    /**
     * Checks if the item matches the item this handler represents
     */
    public boolean matches(ItemStack stack) {
        return item.isSimilar(stack);
    }
}
