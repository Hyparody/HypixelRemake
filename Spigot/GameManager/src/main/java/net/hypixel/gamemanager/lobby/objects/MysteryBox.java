package net.hypixel.gamemanager.lobby.objects;

import net.hypixel.gamemanager.hologram.Hologram;
import net.hypixel.gamemanager.hologram.HologramManager;
import net.hypixel.gamemanager.hologram.UpdatableHologram;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.material.EnderChest;

public class MysteryBox {
    private Location location;
    private BlockFace facing;
    private Hologram hologram;

    public MysteryBox(Location location, BlockFace facing) {
        this.location = location;
        this.facing = facing;
    }

    /**
     * Spawns the Mystery Vault at the given location.
     */
    public void spawn() {
        if (this.hologram != null) this.hologram.remove();;

        this.location.getBlock().setType(Material.ENDER_CHEST);
        BlockState state = this.location.getBlock().getState();
        ((EnderChest) state.getData()).setFacingDirection(facing);
        state.update();

        this.hologram = HologramManager.instance.createUpdatableHologram(location.clone().add(0, 2, 0), (pl, holo) -> {
            char color = holo.ticker % 2 == 0 ? 'c' : 'f';
            holo.setLine(1, "&" + color + "6 Available!");
        }, 20);
        this.hologram.setLine(0, null); // Only shown right after opening, shows reward obtained
        this.hologram.setLine(1, null); // Available count to be updated in the updater
        this.hologram.setLine(2, "&bMystery Vault");
        this.hologram.setLine(3, "&e&lRIGHT CLICK");
    }
}
