package net.hypixel.gamemanager.lobby;

import net.hypixel.gamemanager.HypixelPlayer;
import org.bukkit.entity.Player;

public class LobbyPlayer<L extends Lobby<?, ?, ?>> extends HypixelPlayer {
    private L parent;

    public LobbyPlayer(Player player) {
        super(player);
    }
}
