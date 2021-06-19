package net.hypixel.gamemanager.map;

import lombok.Getter;
import net.hypixel.gamemanager.GameManager;
import net.ultragrav.asyncworld.customworld.CustomWorld;
import net.ultragrav.asyncworld.customworld.SpigotCustomWorld;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.World;

public class MapManager<T extends MapData> {

    @Getter
    private T loadedMapData;

    public MapManager(T loadedMapData) {
        this.loadedMapData = loadedMapData;
    }

    public World createWorld() {
        IntVector3D dimensions = loadedMapData.getSchematic().getDimensions();
        CustomWorld world = new SpigotCustomWorld(GameManager.instance, loadedMapData.getName(), dimensions.getX() / 16 + 1, dimensions.getZ() / 16 + 1);
        world.create(w -> w.pasteSchematic(loadedMapData.getSchematic(), new IntVector3D(0, 60, 0)));
        loadedMapData.initWorld(world.getBukkitWorld());
        return world.getBukkitWorld();
    }

    public void deleteWorld() {
        //TODO
    }

}
