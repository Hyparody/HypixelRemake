package net.hypixel.gamemanager;

import net.hypixel.network.base.connection.packet.database.request.RequestUpdatePlayerData;
import net.hypixel.util.events.EventSubscriptions;
import net.ultragrav.asyncworld.GlobalChunkQueue;
import net.ultragrav.serializer.JsonMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

public class GameManager extends JavaPlugin {
    public static GameManager instance;
    public static MasterConnectionManager connectionManager;

    @Override
    public void onEnable() {
        instance = this;

        connectionManager = new MasterConnectionManager();
        try {
            connectionManager.init("TODO", 123);
            connectionManager.connect();
        } catch (Exception e) {
            e.printStackTrace();
        }

        new EventSubscriptions(this);
        new GlobalChunkQueue(this);
    }

    @Override
    public void onDisable() {

    }
}
