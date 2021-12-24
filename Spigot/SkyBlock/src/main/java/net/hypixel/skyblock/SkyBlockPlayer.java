package net.hypixel.skyblock;

import lombok.Getter;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.skyblock.inventory.containers.Container;
import net.hypixel.skyblock.inventory.ContainerViewer;
import org.bukkit.entity.Player;

public class SkyBlockPlayer extends GamePlayer implements ContainerViewer {
    private SkyBlock skyBlock;

    @Getter
    private Container openContainer;

    public SkyBlockPlayer(Player player, SkyBlock skyBlock) {
        super(player);
        this.skyBlock = skyBlock;
    }
}
