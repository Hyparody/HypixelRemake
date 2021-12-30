package net.hypixel.skyblock.inventory.items;

import net.hypixel.skyblock.inventory.items.type.Item;
import net.minecraft.server.v1_12_R1.ItemStack;

public class SBItem {
    private Item type;
    private int amount;

    public ItemStack toNms() {
        return ItemStack.a; // TODO: Implement
    }
}
