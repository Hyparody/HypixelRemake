package net.hypixel.gamemanager.lobby;

import net.hypixel.gamemanager.GamePlayer;
import org.bukkit.entity.Player;

public class LobbyPlayer<L extends Lobby<?, ?, ?>> extends GamePlayer {
    private L parent;

    public LobbyPlayer(Player player) {
        super(player);
    }
}
