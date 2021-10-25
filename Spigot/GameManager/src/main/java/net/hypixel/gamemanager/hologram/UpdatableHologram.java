package net.hypixel.gamemanager.hologram;

import net.hypixel.util.tasks.Scheduler;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.function.BiConsumer;

public class UpdatableHologram extends HologramImpl {
    public int ticker = 0;

    private BiConsumer<Player, UpdatableHologram> updater;

    public UpdatableHologram(Location location, BiConsumer<Player, UpdatableHologram> updater, int updateInterval) {
        super(location);
        this.updater = updater;
        Scheduler.scheduleSyncRepeatingTaskT(this::update, 0, updateInterval);
    }

    /**
     * Set the updater.
     */
    public void setUpdater(BiConsumer<Player, UpdatableHologram> updater) {
        this.updater = updater;
    }

    /**
     * Get the updater.
     */
    public BiConsumer<Player, UpdatableHologram> getUpdater() {
        return updater;
    }

    /**
     * Update the hologram.
     */
    public void update(Player player) {
        updater.accept(player, this);
    }

    public void update() {
        ticker++;
        Bukkit.getOnlinePlayers().forEach(this::update);
    }
}
