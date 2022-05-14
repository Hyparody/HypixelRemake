package net.hypixel.skyblock;

import net.hypixel.gamemanager.GamePlayer;
import org.bukkit.entity.Player;

public class SkyBlockPlayer extends GamePlayer {
    private SkyBlock skyBlock;

    public SkyBlockPlayer(Player player, SkyBlock skyBlock) {
        super(player);
        this.skyBlock = skyBlock;
    }
}
