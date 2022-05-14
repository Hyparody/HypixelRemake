package net.hypixel.skyblock.inventory.items;

import net.hypixel.skyblock.inventory.items.type.Item;
import net.hypixel.util.items.ItemBuilder;

public class SBItem {
    private Item type;
    private int amount;

    public ItemBuilder build() {
        return new ItemBuilder(type.type);
    }
}
