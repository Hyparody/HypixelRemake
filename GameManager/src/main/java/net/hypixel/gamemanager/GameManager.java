package net.hypixel.gamemanager;

import net.hypixel.util.events.EventSubscriptions;
import net.ultragrav.asyncworld.GlobalChunkQueue;
import org.bukkit.plugin.java.JavaPlugin;

public class GameManager extends JavaPlugin {
    public static GameManager instance;

    @Override
    public void onEnable() {
        instance = this;

        new EventSubscriptions(this);
        new GlobalChunkQueue(this);
    }

    @Override
    public void onDisable() {

    }
}
