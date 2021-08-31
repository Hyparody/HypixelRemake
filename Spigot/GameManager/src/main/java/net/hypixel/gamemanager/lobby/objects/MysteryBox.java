package net.hypixel.gamemanager.lobby.objects;

import net.hypixel.gamemanager.hologram.Hologram;
import net.hypixel.gamemanager.hologram.HologramManager;
import org.bukkit.Location;
import org.bukkit.Material;

import java.net.URL;

public class MysteryBox {
    private Location location;
    private Hologram hologram;

    public MysteryBox(Location location) {
        this.location = location;
    }

    /**
     * Spawns the Mystery Vault at the given location.
     */
    public void spawn() {
        if (this.hologram != null) this.hologram.remove();;

        this.location.getBlock().setType(Material.ENDER_CHEST); // TODO: Facing direction

        this.hologram = HologramManager.instance.createUpdatableHologram(location.clone().add(0.5, 2, 0.5), (pl, holo) -> {
            holo.setLine(1, "&c6 Available!");
        }, 20);
        this.hologram.setLine(0, null); // Only shown right after opening, shows reward obtained
        this.hologram.setLine(1, null); // Available count to be updated in the updater
        this.hologram.setLine(2, "&bMystery Vault");
        this.hologram.setLine(3, "&e&lRIGHT CLICK");
    }
}
