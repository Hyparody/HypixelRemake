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

    private final Set<HypixelPlayer> saveQueue = new HashSet<>();
    private final ReentrantLock saveQueueLock = new ReentrantLock();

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

    public void queueSaveData(HypixelPlayer player) {
        saveQueueLock.lock();
        saveQueue.add(player);
        saveQueueLock.unlock();
    }

    public void flushPlayerDataSaveQueue() {
        if(connectionManager.client.getConnection() == null)
            return;

        saveQueueLock.lock();
        List<HypixelPlayer> save = new ArrayList<>(saveQueue);
        saveQueue.clear();
        saveQueueLock.unlock();

        for (HypixelPlayer hypixelPlayer : save) {
            savePlayerData(hypixelPlayer);
        }
    }

    public void savePlayerData(HypixelPlayer player) {
        if(connectionManager.client.getConnection() == null)
            return;

        JsonMeta meta = player.getFullData();
        meta = meta.reduce();
        RequestUpdatePlayerData request = new RequestUpdatePlayerData(player.getId(), meta);
        connectionManager.client.request(request);
    }
}
