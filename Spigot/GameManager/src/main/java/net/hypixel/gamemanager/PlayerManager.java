package net.hypixel.gamemanager;

import net.hypixel.util.tasks.Scheduler;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerManager<T extends HypixelPlayer> {

    private final Map<UUID, T> players;

    public PlayerManager() {
        this.players = new ConcurrentHashMap<>();
        Scheduler.scheduleSyncRepeatingTaskT(() -> players.forEach((a, p) -> {
            if (p.isOnline()) p.update();
        }), 5, 5);
    }

    public List<T> getPlayers() {
        return new ArrayList<>(players.values());
    }

    public void clear() {
        this.players.clear();
    }

    public T getPlayer(UUID id) {
        return players.get(id);
    }

    public T getPlayer(Player player) {
        return getPlayer(player.getUniqueId());
    }

    public void addPlayer(T player) {
        if(player == null) return;
        if (!players.containsKey(player.getId())) {
            players.put(player.getId(), player);
        }
    }
    public void removePlayer(T player) {
        players.remove(player.getId());
    }
}
