package net.hypixel.bedwars.map;

import lombok.Getter;
import lombok.Setter;
import net.ultragrav.serializer.GravSerializable;
import org.bukkit.Location;
import org.bukkit.World;

/**
 * The most abstract form of generator data.
 * Contains only its location and the init method
 */
@Getter
@Setter
public abstract class AbstractGeneratorData implements GravSerializable {
    protected Location location;
    public abstract void init(World world, int mapHeight);
}
