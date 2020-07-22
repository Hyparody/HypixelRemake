package net.hypixel.gamemanager;

import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
public abstract class HypixelPlayer {
    private UUID id;
    private Player player;

    public HypixelPlayer(Player player) {
        this.id = player.getUniqueId();
        this.player = player;
    }

}
