package net.hypixel.gamemanager.map;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.GameManager;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.timings.TimingManager;
import net.ultragrav.asyncworld.AsyncWorld;
import net.ultragrav.asyncworld.SpigotAsyncWorld;
import net.ultragrav.asyncworld.customworld.CustomWorld;
import net.ultragrav.asyncworld.customworld.SpigotCustomWorld;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.utils.CuboidRegion;
import net.ultragrav.utils.IntVector3D;
import net.ultragrav.utils.Vector3D;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.weather.WeatherChangeEvent;

/**
 * Manages the map
 */
public class MapManager<T extends MapData> {

    @Getter
    private CustomWorld world = null;

    @Getter
    private T loadedMapData;

    @Getter
    private Schematic lobbySchematic;

    @Getter
    private Location lobbySpawnLocation;

    @Getter
    @Setter
    private boolean weatherEnabled = false;

    public MapManager(T loadedMapData, Schematic lobbySchematic) {
        this.loadedMapData = loadedMapData;
        this.lobbySchematic = lobbySchematic;
        EventSubscriptions.instance.subscribe(this);
    }

    /**
     * Recalculate lobby spawn location
     */
    public void invalidateLobbySpawnLocation() {
        lobbySpawnLocation = new Location(getWorld().getBukkitWorld(),
                0,
                Game.MAP_HEIGHT + getLoadedMapData().getSchematic().getDimensions().getY() + lobbySchematic.getOrigin().getY(),
                0);
    }

    /**
     * Destroy the lobby
     */
    public void destroyLobby(boolean sync) {
        if (world == null) {
            return;
        }

        AsyncWorld world = new SpigotAsyncWorld(getWorld().getBukkitWorld());

        TimingManager.startTiming("map.lobby.destroy");
        try {
            Vector3D vec = new Vector3D(
                    0,
                    Game.MAP_HEIGHT + getLoadedMapData().getSchematic().getDimensions().getY() + lobbySchematic.getOrigin().getY(), //Map height + void height
                    0);

            vec = vec.subtract(lobbySchematic.getOrigin().asVector());

            CuboidRegion region = new CuboidRegion(null, vec, vec.add(lobbySchematic.getDimensions().asVector()));
            world.setBlocks(region, () -> (short) 0);

            if (!sync) {
                world.flush().thenAccept((r) -> TimingManager.endTiming("map.lobby.destroy"));
            }
        } finally {
            if (sync) {
                world.syncFlush(2000);
                TimingManager.endTiming("map.lobby.destroy");
            }
        }
    }

    /**
     * Place the lobby
     */
    public void placeLobby(boolean sync) {
        if (world == null) {
            throw new IllegalStateException("World hasn't been created yet!");
        }

        AsyncWorld world = new SpigotAsyncWorld(getWorld().getBukkitWorld());

        TimingManager.startTiming("map.lobby.place");
        try {
            System.out.println("Pasting Lobby");
            world.pasteSchematic(lobbySchematic, new IntVector3D(
                    0,
                    Game.MAP_HEIGHT + getLoadedMapData().getSchematic().getDimensions().getY() + lobbySchematic.getOrigin().getY(), //Map height + void height
                    0));

            if (!sync) {
                world.flush().thenAccept((r) -> TimingManager.endTiming("map.lobby.place"));
            }
        } finally {
            if (sync) {
                System.out.println("Flushing");
                world.syncFlush(2000);
                System.out.println("Done flushing");
                TimingManager.endTiming("map.lobby.place");
            }
        }
    }

    /**
     * Create the world, the map will be placed into the world by the time this function returns
     */
    public World createWorld(int mapHeight) {

        if (world != null) {
            throw new IllegalStateException("World already exists!");
        }

        TimingManager.startTiming("map.world.create");
        try {
            IntVector3D dimensions = loadedMapData.getSchematic().getDimensions();
            world = new SpigotCustomWorld(GameManager.instance, loadedMapData.getName(), dimensions.getX() / 16 + 1, dimensions.getZ() / 16 + 1);
            world.create(w -> {
                long ms = System.currentTimeMillis();
                w.pasteSchematic(loadedMapData.getSchematic(), new IntVector3D(0, mapHeight, 0), true);
                ms = System.currentTimeMillis() - ms;
                System.out.println("TOOK: " + ms + " MAP VOLUME: " + loadedMapData.getSchematic().getDimensions().getArea() + " blocks");
            });
        } finally {
            TimingManager.endTiming("map.world.create");
        }

        loadedMapData.init(world.getBukkitWorld(), mapHeight);

        invalidateLobbySpawnLocation();

        return world.getBukkitWorld();
    }

    /**
     * Unloads the world and removes any reference to it
     */
    public void deleteWorld() {
        world.unload();
        world = null;
    }

    @EventSubscription
    private void onWeatherChange(WeatherChangeEvent event) {
        if(event.toWeatherState() && !weatherEnabled)
            event.setCancelled(true);
    }
}
