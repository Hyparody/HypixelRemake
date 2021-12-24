package net.hypixel.skyblock.inventory.containers;

import lombok.Getter;
import net.hypixel.skyblock.inventory.ContainerViewer;
import net.hypixel.skyblock.inventory.items.SBItem;
import net.minecraft.server.v1_12_R1.ItemStack;
import net.minecraft.server.v1_12_R1.NonNullList;
import net.minecraft.server.v1_12_R1.PacketPlayOutSetSlot;
import net.minecraft.server.v1_12_R1.PacketPlayOutWindowItems;

import java.util.ArrayList;
import java.util.List;

public class Container {
    private List<ContainerViewer> viewers = new ArrayList<>();

    private int windowId = -1; // TODO

    private String title;
    @Getter
    private int size;
    @Getter
    private SBItem[] items;

    public Container(int size) {
        this.size = size;
    }

    public void setItems(SBItem[] items) {

    }

    private PacketPlayOutSetSlot createSlotPacket(int slot) {
        SBItem item = items[slot];
        ItemStack it;
        if (item == null) {
            it = ItemStack.a;
        } else {
            it = item.toNms();
        }
        return new PacketPlayOutSetSlot(windowId, slot, it);
    }
    private PacketPlayOutWindowItems createWindowItemsPacket() {
        NonNullList<ItemStack> its = NonNullList.a(size, ItemStack.a);

        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) continue;
            its.set(i, items[i].toNms());
        }

        return new PacketPlayOutWindowItems(windowId, its);
    }
}
