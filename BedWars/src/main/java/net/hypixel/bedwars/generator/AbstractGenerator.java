package net.hypixel.bedwars.generator;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.map.AbstractGeneratorData;
import net.hypixel.gamemanager.map.MapDataPoint;
import net.ultragrav.serializer.GravSerializable;
import org.bukkit.Location;

@RequiredArgsConstructor
@Getter
public abstract class AbstractGenerator<T extends AbstractGeneratorData> implements GravSerializable, MapDataPoint {
    private final Bedwars game;
    private final T data;

    public Location getGenerationLocation() {
        Location location = getData().getLocation().clone();
        location.setWorld(game.getMapManager().getWorld().getBukkitWorld());
        return location;
    }

    /**
     * Called once per tick
     */
    public abstract void update();

//        @Override
//        public void init(World world, int mapHeight) {
//            data.init(world, mapHeight);
//        }
}
