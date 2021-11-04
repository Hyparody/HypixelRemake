package net.hypixel.network.master.map;

import net.hypixel.network.base.connection.packet.map.request.RequestMap;
import net.hypixel.network.base.connection.packet.map.response.ResponseMap;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameModes;
import net.hypixel.network.base.map.HypixelMap;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.event.MasterEvents;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.compressors.StandardCompressor;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

public class MasterMapManager {

    private final ReentrantLock lock = new ReentrantLock();
    private final Map<String, HypixelMap> byName = new HashMap<>();
    private final Map<GameMode, List<HypixelMap>> modeByName = new HashMap<>();

    private final ExecutorService service = Executors.newCachedThreadPool();

    private final File folder;

    public MasterMapManager(File folder) {
        this.folder = folder;
        loadAll();
        MasterRequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, MasterMapManager.class);
    }

    /**
     * Load all maps in the map folder.
     */
    private void loadAll() {
        lock.lock();
        File[] files = folder.listFiles();
        assert files != null;
        for (File file : files) {
            try {
                HypixelMap hypixelMap = load(file);
                byName.put(hypixelMap.name.toLowerCase(), hypixelMap);
            } catch (IOException e) {
                MasterControl.getInstance().logger.error("Could not load map " + file.getName() + ".");
                e.printStackTrace();
            }
        }
        lock.unlock();
    }

    /**
     * Load a map from a file.
     */
    private HypixelMap load(File file) throws IOException {
        JsonMeta meta = JsonMeta.deserialize(new GravSerializer(new FileInputStream(file)));
        GameMode mode = meta.get("mode") == null ? null : GameModes.REGISTRY.get(meta.get("mode"));
        String name = meta.get("name");
        byte[] data = meta.get("data");
        boolean compressed = meta.get("data_compressed");
        if (!compressed) { //Compress if not already compressed.
            data = StandardCompressor.instance.compress(data);
        }
        return new HypixelMap(data, name, mode);
    }

    /**
     * Get a map that is loaded.
     */
    public HypixelMap getMap(String name) {
        lock.lock();
        try {
            return byName.get(name.toLowerCase());
        } finally {
            lock.unlock();
        }
    }

    @MasterRequestSubscription
    private void onRequestMap(Server server, RequestMap request) {
        service.submit(() -> {
            HypixelMap map = getMap(request.mapName);
            server.connection.respond(request.reqId, new ResponseMap(map));
        });
    }
}
