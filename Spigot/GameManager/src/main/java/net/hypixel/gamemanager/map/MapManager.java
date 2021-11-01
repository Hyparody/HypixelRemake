package net.hypixel.gamemanager.map;

import net.hypixel.gamemanager.GameManager;
import net.hypixel.gamemanager.map.creator.MapParser;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.timings.TimingManager;
import net.ultragrav.asyncworld.customworld.CustomWorld;
import net.ultragrav.asyncworld.customworld.SpigotCustomWorld;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.World;
import org.bukkit.event.weather.WeatherChangeEvent;

public class MapManager<T extends MapData> {
    protected CustomWorld world = null;
    private MapParser<T> mapParser;
    private MapFile rawMapData;
    public T data;
    private boolean weatherEnabled = false;

    public MapManager(MapParser<T> parser, MapFile rawData) {
        this.mapParser = parser;
        this.rawMapData = rawData;
        this.data = parser.handle(rawData);
        EventSubscriptions.instance.subscribe(this, MapManager.class);
    }

    /**
     * Create the world, the map will be placed into the world by the time this function returns
     */
    public World createWorld(int mapHeight) {

        if (world != null) {
            throw new IllegalStateException("World already exists!");
        }

        long ms = System.currentTimeMillis();

        TimingManager.startTiming("map.world.create");
        try {
            IntVector3D dimensions = data.getSchematic().getDimensions();
            world = new SpigotCustomWorld(GameManager.instance, data.getName(), dimensions.getX() / 16 + 1, dimensions.getZ() / 16 + 1);
            world.create(w -> w.pasteSchematic(data.getSchematic(), new IntVector3D(0, mapHeight, 0), true));
        } finally {
            TimingManager.endTiming("map.world.create");
        }

        // Configure the world
        world.getBukkitWorld().setGameRuleValue("doMobSpawning", "false");

        data.init(world.getBukkitWorld(), mapHeight);

        ms = System.currentTimeMillis() - ms;
        System.out.println("Created map in " + ms + "ms.");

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
        if (event.toWeatherState() && !weatherEnabled)
            event.setCancelled(true);
    }

    public void setWeatherEnabled(boolean weatherEnabled) {
        this.weatherEnabled = weatherEnabled;
    }

    public net.ultragrav.asyncworld.customworld.CustomWorld getWorld() {
        return this.world;
    }

    public T getData() {
        return this.data;
    }

    public boolean isWeatherEnabled() {
        return this.weatherEnabled;
    }
}
