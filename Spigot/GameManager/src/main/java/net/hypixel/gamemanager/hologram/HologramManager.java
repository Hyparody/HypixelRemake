package net.hypixel.gamemanager.hologram;

import org.bukkit.Location;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A class for creating and managing holograms.
 */
public class HologramManager {

    private final Map<UUID, Hologram> hologramMap = new HashMap<>();

    public HologramManager() {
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
