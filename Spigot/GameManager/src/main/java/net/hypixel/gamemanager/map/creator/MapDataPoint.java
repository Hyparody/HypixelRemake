package net.hypixel.gamemanager.map.creator;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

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

    public Location getBukkitLocationCenter() {
        return getBukkitLocation().add(0.5, 0, 0.5);
    }

    /**
     * Get Bukkit location with possible offset (default line 3)
     *
     * @return Bukkit location
     */
    public Location getBukkitLocationOffset() {
        return getBukkitLocationOffset(3);
    }

    /**
     * Get Bukkit location with possible offset
     *
     * @param line Line of offset
     * @return Bukkit location
     */
    public Location getBukkitLocationOffset(int line) {
        String offsetStr = lines[line];
        Vector offset = new Vector(0, 0, 0);
        if (!offsetStr.isEmpty()) {
            String[] strs = offsetStr.split(" ");
            offset.setX(Double.parseDouble(strs[0]));
            offset.setY(Double.parseDouble(strs[0]));
            offset.setZ(Double.parseDouble(strs[0]));
        }
        return getBukkitLocationCenter().add(offset);
    }
}
