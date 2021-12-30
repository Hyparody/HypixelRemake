package net.hypixel.skyblock.inventory.items.utils;

import net.minecraft.server.v1_12_R1.Item;
import net.minecraft.server.v1_12_R1.ItemStack;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.util.CraftMagicNumbers;

import java.util.List;

public class NMSItemBuilder {
    private Material type;
    private int count = 1;
    private int data = 0;
    private List<String> lore;
    private NBTTagCompound additionalNBT = new NBTTagCompound();

    // TODO: Create setters that return this

    public ItemStack asItem() {
        Item type = CraftMagicNumbers.getItem(this.type);

        ItemStack item = new ItemStack(type, count, data);

        if (this.lore != null) additionalNBT.set("display.Lore", NMSHelper.stringList(this.lore));

        item.setTag(additionalNBT);

        return item;
    }
}
