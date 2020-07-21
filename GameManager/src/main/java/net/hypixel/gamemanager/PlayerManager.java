package net.hypixel.gamemanager;

import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class PlayerManager<T extends HypixelPlayer> {
    private List<T> players;

    public PlayerManager() {
        this.players = new ArrayList<>();
    }

    public T getPlayer(UUID id) {
        for (T player : players) {
            if (player.getId().equals(id)) {
                return player;
            }
        }
        return null;
    }

    public void addPlayer(T player) {
        if (!players.contains(player)) {
            players.add(player);
        }
    }
}
