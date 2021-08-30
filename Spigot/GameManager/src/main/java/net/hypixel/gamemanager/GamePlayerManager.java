package net.hypixel.gamemanager;

import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.network.base.player.HypixelPlayer;
import net.hypixel.network.base.player.HypixelPlayerManager;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GamePlayerManager<T extends GamePlayer> extends HypixelPlayerManager<T> {
    public GamePlayerManager(MasterConnectionManager client) {
        super(client);
        Scheduler.scheduleSyncRepeatingTaskT(() -> getPlayers().forEach((p) -> {
            if (p.isOnline()) p.update();
        }), 5, 5);
    }

    public T getPlayer(HumanEntity player) {
        return getPlayer(player.getUniqueId());
    }
}
