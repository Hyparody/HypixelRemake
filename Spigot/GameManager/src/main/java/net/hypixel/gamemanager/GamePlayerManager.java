package net.hypixel.gamemanager;

import net.hypixel.network.base.player.HypixelPlayerManager;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.entity.HumanEntity;

public class GamePlayerManager<T extends GamePlayer> extends HypixelPlayerManager<T> {
    public GamePlayerManager(MasterConnectionManager client) {
        super(client);
        Scheduler.scheduleSyncRepeatingTaskT(() -> getPlayers().forEach((p) -> {
            if (p.isOnline()) p.update();
            flushSaveQueue();
        }), 5, 5);
    }

    public T getPlayer(HumanEntity player) {
        return getPlayer(player.getUniqueId());
    }
}
