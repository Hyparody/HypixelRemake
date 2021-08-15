package net.hypixel.gamemanager;

import net.hypixel.network.base.connection.packet.database.request.RequestUpdatePlayerData;
import net.hypixel.util.events.EventSubscriptions;
import net.ultragrav.asyncworld.GlobalChunkQueue;
import net.ultragrav.serializer.JsonMeta;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

public class GameManager extends JavaPlugin {
    public static GameManager instance;

    @Override
    public void onEnable() {
        instance = this;
        new EventSubscriptions(this);
        new GlobalChunkQueue(this);

        File file = new File("lobby.json");
        if (file.exists()) {
            //
        }
    }

    @Override
    public void onDisable() {

    }
}
