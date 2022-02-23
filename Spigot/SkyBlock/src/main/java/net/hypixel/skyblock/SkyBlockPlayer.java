package net.hypixel.skyblock;

import lombok.Getter;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.skyblock.inventory.containers.Container;
import net.hypixel.skyblock.inventory.ContainerViewer;
import net.hypixel.skyblock.inventory.items.SBItem;
import net.minecraft.server.v1_12_R1.InventoryClickType;
import org.bukkit.entity.Player;

public class SkyBlockPlayer extends GamePlayer implements ContainerViewer {
    private SkyBlock skyBlock;

    @Getter
    private Container openContainer = null;
    @Getter
    private SBItem cursor = null;

    public SkyBlockPlayer(Player player, SkyBlock skyBlock) {
        super(player);
        this.skyBlock = skyBlock;
    }


    /*
     *   INVENTORY HANDLING
     */

    @Override
    public void closeContainer() {
        // TODO: Close handler on window?

        this.openContainer = null;

        if (this.cursor != null) {
            // TODO: Try to drop cursor.
        }
    }

    @Override
    public boolean clickWindow(int id, int slot, int button, short action, InventoryClickType type) {
        return false;
    }
}
