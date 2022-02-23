package net.hypixel.skyblock.inventory;

import net.hypixel.skyblock.inventory.containers.Container;
import net.minecraft.server.v1_12_R1.InventoryClickType;

public interface ContainerViewer {
    Container getOpenContainer();

    /**
     *
     * @return
     */
    boolean clickWindow(int id, int slot, int button, short action, InventoryClickType type);
    void closeContainer();
}
