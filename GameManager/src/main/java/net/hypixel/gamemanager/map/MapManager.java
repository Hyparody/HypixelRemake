package net.hypixel.gamemanager.map;

import lombok.Getter;
import net.hypixel.gamemanager.GameManager;
import net.hypixel.util.timings.TimingManager;
import net.ultragrav.asyncworld.AsyncWorld;
import net.ultragrav.asyncworld.SpigotAsyncWorld;
import net.ultragrav.asyncworld.customworld.CustomWorld;
import net.ultragrav.asyncworld.customworld.SpigotCustomWorld;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Location;
import org.bukkit.World;

public class MapManager<T extends MapData> {

    @Getter
    private CustomWorld world = null;

    @Getter
    private T loadedMapData;

    @Getter
    private Schematic lobbySchematic;

    @Getter
    private Location lobbySpawnLocation;

    public MapManager(T loadedMapData, Schematic lobbySchematic) {
        this.loadedMapData = loadedMapData;
        this.lobbySchematic = lobbySchematic;
        invalidateLobbySpawnLocation();
    }

    public void invalidateLobbySpawnLocation() {
        lobbySpawnLocation = new Location(getWorld().getBukkitWorld(),
                getLoadedMapData().getSchematic().getDimensions().getX() / 2D,
                getLoadedMapData().getMapHeight() + 50 + 1.5,
                getLoadedMapData().getSchematic().getDimensions().getZ() / 2D);
    }

    public void placeLobby(boolean sync) {
        if (world == null) {
            throw new IllegalStateException("World hasn't been created yet!");
        }

        AsyncWorld world = new SpigotAsyncWorld(getWorld().getBukkitWorld());

        if (sync) {
            TimingManager.startTiming("map.lobby.place");
        }
        try {
            world.pasteSchematic(lobbySchematic, new IntVector3D(
                    loadedMapData.getSchematic().getDimensions().getX() / 2 - lobbySchematic.getDimensions().getX() / 2,
                    50 + loadedMapData.getMapHeight(), //Map height + void height
                    loadedMapData.getSchematic().getDimensions().getZ() / 2 - lobbySchematic.getDimensions().getZ() / 2));

            if(!sync) {
                world.flush();
            }
        } finally {
            if (sync) {
                world.syncFlush(2000);
                TimingManager.endTiming("map.lobby.place");
            }
        }
    }

    public World createWorld() {

        if (world != null) {
            throw new IllegalStateException("World already exists!");
        }

        TimingManager.startTiming("map.world.create");
        try {
            IntVector3D dimensions = loadedMapData.getSchematic().getDimensions();
            world = new SpigotCustomWorld(GameManager.instance, loadedMapData.getName(), dimensions.getX() / 16 + 1, dimensions.getZ() / 16 + 1);
            world.create(w -> w.pasteSchematic(loadedMapData.getSchematic(), new IntVector3D(0, 50, 0)));
            loadedMapData.initWorld(world.getBukkitWorld());
        } finally {
            TimingManager.endTiming("map.world.create");
        }

        return world.getBukkitWorld();
    }

    public void deleteWorld() {
        world.unload();
        world = null;
    }

}
