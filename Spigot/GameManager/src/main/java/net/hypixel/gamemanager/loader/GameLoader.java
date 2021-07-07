package net.hypixel.gamemanager.loader;

import net.hypixel.gamemanager.GameManager;
import net.hypixel.gamemanager.game.Game;
import net.ultragrav.serializer.GravSerializer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class GameLoader {
    private LoaderData data;

    private Game<?, ?, ?> loadedPlugin;

    public GameLoader(GameManager parent) {
        File loaderFile = new File("loader.data");
        try {
            this.data = LoaderData.deserialize(new GravSerializer(new FileInputStream(loaderFile)));
        } catch (IOException e) {
            e.printStackTrace();
            Bukkit.getLogger().warning("Error getting loader data");
        }

        if (data != null) {
            load();
        }
    }

    private boolean checkGamePluginLoaded() {
        for (Plugin pl : Bukkit.getPluginManager().getPlugins()) {
            if (pl instanceof Game) {
                loadedPlugin = (Game<?, ?, ?>) pl;
                return true;
            }
        }
        return false;
    }

    private boolean checkMapLoaded() {
        File mapFile = new File(loadedPlugin.getDataFolder(), "map.map");
        return mapFile.exists();
    }

    public void load() {
        if (!checkGamePluginLoaded()) {
            loadPlugin();
        }
        if (!checkMapLoaded()) {
            loadMap();
        }
    }

    public void loadPlugin() {
        // TODO: Load plugin
    }

    public void loadMap() {
        // TODO: Load map
    }
}
