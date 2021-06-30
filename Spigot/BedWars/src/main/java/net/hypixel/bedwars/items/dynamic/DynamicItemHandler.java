package net.hypixel.bedwars.items.dynamic;

import net.hypixel.bedwars.Bedwars;
import org.bukkit.inventory.ItemStack;

public abstract class DynamicItemHandler {

    public ItemStack item;
    public Bedwars game;

    public DynamicItemHandler(ItemStack item) {
        this.item = item;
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

    protected void onInit(Bedwars game) {

    }
}
