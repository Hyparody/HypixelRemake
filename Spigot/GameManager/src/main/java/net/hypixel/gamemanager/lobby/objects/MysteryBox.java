package net.hypixel.gamemanager.lobby.objects;

import net.hypixel.gamemanager.hologram.Hologram;
import net.hypixel.gamemanager.hologram.HologramManager;
import net.hypixel.gamemanager.hologram.UpdatableHologram;
import org.bukkit.Location;
import org.bukkit.Material;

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
            char color = ((UpdatableHologram) holo).ticker % 2 == 0 ? 'c' : 'f';
            holo.setLine(1, "&" + color + "6 Available!");
        }, 20);
        this.hologram.setLine(0, null); // Only shown right after opening, shows reward obtained
        this.hologram.setLine(1, null); // Available count to be updated in the updater
        this.hologram.setLine(2, "&bMystery Vault");
        this.hologram.setLine(3, "&e&lRIGHT CLICK");
    }
}
