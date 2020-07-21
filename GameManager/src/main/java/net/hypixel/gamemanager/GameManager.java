package net.hypixel.gamemanager;

import org.bukkit.plugin.java.JavaPlugin;

public class GameManager extends JavaPlugin {
    public static GameManager instance;

    @Override
    public void onEnable() {
        instance = this;
    }

    @Override
    public void onDisable() {

    }
}
