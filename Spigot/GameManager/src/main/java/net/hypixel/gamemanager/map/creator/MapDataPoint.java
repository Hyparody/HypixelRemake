package net.hypixel.gamemanager.map.creator;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;

@Getter
@AllArgsConstructor
public class MapDataPoint {
    private MapCreator parent;

    private IntVector3D pos;
    private int direction;
    private String[] lines;

    public BlockFace getBlockFace() {
        int ord = (int) (Math.round(direction / 4d) & 0xF);
        return BlockFace.values()[ord];
    }

    public float getYaw() {
        return direction * 22.5f;
    }

    public Location getBukkitLocation() {
        return pos.subtract(parent.getOrigin()).toBukkitVector().toLocation(null, getYaw(), 0);
    }
}
