package net.hypixel.gamemanager.map;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.gamemanager.map.creator.MapParser;
import net.hypixel.util.timings.TimingManager;
import net.ultragrav.asyncworld.AsyncWorld;
import net.ultragrav.asyncworld.SpigotAsyncWorld;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.utils.CuboidRegion;
import net.ultragrav.utils.IntVector3D;
import net.ultragrav.utils.Vector3D;
import org.bukkit.Location;
import org.bukkit.World;

/**
 * Manages the map
 */
public class LobbiedMapManager<T extends MapData> extends MapManager<T> {

    @Getter
    @Setter
    private Schematic lobbySchematic;

    @Getter
    private Location lobbySpawnLocation;

    public LobbiedMapManager(MapParser<T> mapParser, MapFile file, Schematic lobbySchematic) {
        super(mapParser, file);
        this.lobbySchematic = lobbySchematic;
    }

    /**
     * Recalculate lobby spawn location
     */
    public void invalidateLobbySpawnLocation() {
        lobbySpawnLocation = new Location(getWorld().getBukkitWorld(),
                0.5,
                Game.MAP_HEIGHT + getData().getSchematic().getDimensions().getY() + lobbySchematic.getOrigin().getY(),
                0.5);
    }


    @Override
    public World createWorld(int mapHeight) {
        World world = super.createWorld(mapHeight);
        invalidateLobbySpawnLocation();
        return world;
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
                    Game.MAP_HEIGHT + getData().getSchematic().getDimensions().getY() + lobbySchematic.getOrigin().getY(), //Map height + void height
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
            world.pasteSchematic(lobbySchematic, new IntVector3D(
                    0,
                    Game.MAP_HEIGHT + getData().getSchematic().getDimensions().getY() + lobbySchematic.getOrigin().getY(), //Map height + void height
                    0));

            if (!sync) {
                world.flush().thenAccept((r) -> TimingManager.endTiming("map.lobby.place"));
            }
        } finally {
            if (sync) {
                world.syncFlush(2000);
                TimingManager.endTiming("map.lobby.place");
            }
        }
    }

}
