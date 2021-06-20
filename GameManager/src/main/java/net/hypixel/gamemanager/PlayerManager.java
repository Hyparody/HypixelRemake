package net.hypixel.gamemanager;

import lombok.Getter;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.gamemanager.game.TeamGame;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class PlayerManager<T extends HypixelPlayer> {
    private final List<T> players;

    public PlayerManager() {
        this.players = new ArrayList<>();
        Scheduler.scheduleSyncRepeatingTaskT(() -> players.forEach(HypixelPlayer::update), 5, 5);
    }

    public T getPlayer(UUID id) {
        for (T player : players) {
            if (player.getId().equals(id)) {
                return player;
            }
        }
        return null;
    }
    public T getPlayer(Player player) {
        return getPlayer(player.getUniqueId());
    }

    public void addPlayer(T player) {
        if (!players.contains(player)) {
            players.add(player);
        }
    }
    public void removePlayer(T player) {
        players.remove(player);
    }
}
