package net.hypixel.gamemanager.hologram;

import net.hypixel.util.tasks.Scheduler;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;

/**
 * A class for creating and managing holograms.
 */
public class HologramManager {
    public static final HologramManager instance = new HologramManager();

    private final Map<UUID, Hologram> hologramMap = new HashMap<>();

    public HologramManager() {
        Scheduler.scheduleSyncRepeatingTaskT(this::tick, 0, 1);
    }

    private void tick() {
        hologramMap.values().forEach(Hologram::tick);
    }

    /**
     * Create a new hologram, set the text, and add it to this manager.
     */
    public Hologram createHologram(Location location) {
        //Create a new hologram.
        Hologram hologram = new HologramImpl(location);

        //Add it to the map.
        hologramMap.put(hologram.getId(), hologram);

        return hologram;
    }

    /**
     * Create an updatable hologram.
     *
     * @param location       Location
     * @param updater        Updater
     * @param updateInterval Update interval in ticks
     */
    public Hologram createUpdatableHologram(Location location, BiConsumer<Player, UpdatableHologram> updater, int updateInterval) {
        //Create a new hologram.
        Hologram hologram = new UpdatableHologram(location, updater, updateInterval);

        //Add it to the map.
        hologramMap.put(hologram.getId(), hologram);

        return hologram;
    }

    public HologramVirtual getVirtualHologram(Location location) {
        //Create a new hologram.
        HologramVirtual hologram = new HologramVirtual(location);

        //Add it to the map.
        hologramMap.put(hologram.getId(), hologram);

        return hologram;
    }

    /**
     * Remove a hologram and destroy it.
     */
    public void removeHologram(Hologram hologram) {
        if (hologramMap.remove(hologram.getId()) != null) {
            hologram.remove();
        }
    }

    /**
     * Get a hologram by id.
     */
    public Hologram getHologram(UUID id) {
        return hologramMap.get(id);
    }


    /**
     * Get a copy of the hologram map.
     */
    public Map<UUID, Hologram> getHolograms() {
        return new HashMap<>(hologramMap);
    }
}
