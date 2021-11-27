package net.hypixel.network.master.map;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameModes;
import net.hypixel.network.base.map.HypixelMap;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.event.MasterEventHandler;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.event.ServerDisconnectEvent;
import net.hypixel.network.master.event.ServerIdentifyEvent;
import net.hypixel.network.master.key.MasterKey;
import net.hypixel.network.packet.basic.request.RequestIdentifyMapedit;
import net.hypixel.network.packet.basic.response.EmptyResponse;
import net.hypixel.network.packet.map.request.RequestMap;
import net.hypixel.network.packet.map.request.RequestMapEdit;
import net.hypixel.network.packet.map.request.RequestSaveMap;
import net.hypixel.network.packet.map.response.ResponseMap;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.compressors.StandardCompressor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;

public class MasterMapManager {
    public Logger logger = LoggerFactory.getLogger("MasterMapManager");

    private final ReentrantLock lock = new ReentrantLock();
    private final Map<String, HypixelMap> byName = new HashMap<>();

    private final ExecutorService service = Executors.newCachedThreadPool();

    private final File folder;

    private final Map<String, MapEditServer> mapEditByName = new HashMap<>();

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

    private void save(String name) throws IOException {
        HypixelMap map = getMap(name);
        if (map == null) return;

        File f = new File(folder, name);
        JsonMeta meta = new JsonMeta();
        if (map.mode != null)
            meta.set("mode", map.mode.dbName);
        meta.set("name", map.name);
        meta.set("data", map.map);
        meta.set("data_compressed", true);
        GravSerializer ser = new GravSerializer();
        meta.serialize(ser);
        ser.writeToStream(new FileOutputStream(f));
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

    public MapEditServer getMapEdit(String name) {
        lock.lock();
        MapEditServer mapEditServer = mapEditByName.get(name);
        lock.unlock();
        return mapEditServer;
    }

    public Set<MapEditServer> getMapEdits() {
        lock.lock();
        Set<MapEditServer> set = new HashSet<>(mapEditByName.values());
        lock.unlock();
        return set;
    }

    @MasterRequestSubscription
    private void onRequestMap(Server server, RequestMap request) {
        service.submit(() -> {
            HypixelMap map = getMap(request.mapName);
            server.connection.respond(request.reqId, new ResponseMap(map));
        });
    }

    @MasterRequestSubscription
    private void onRequestMap(ServerConnection connection, RequestMap request) {
        service.submit(() -> {
            HypixelMap map = getMap(request.mapName);
            connection.respond(request.reqId, new ResponseMap(map));
        });
    }

    @MasterRequestSubscription
    private void onRequestSaveMap(MapEditServer mapEditServer, RequestSaveMap request) {
        service.submit(() -> {
            HypixelMap map = getMap(request.mapName);
            if (map == null) {
                return;
            }
            map.map = request.newData;
            try {
                save(map.name);
                mapEditServer.connection.respond(request.reqId, new EmptyResponse());
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    @MasterRequestSubscription
    private void onRequestMapEdit(Server server, RequestMapEdit request) {
        MasterKey key = MasterControl.getInstance().keyManager.generate("mapEdit", 1);
        MasterControl.getInstance().serverManager.createServer(ServerCreationSettings.builder(key.key)
                .serverType(ServerType.MAP_EDIT)
                .map(request.mapName)
                .build()
        ).thenAccept(info -> awaitMapEdit(info.name, srv -> MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player).send(srv)));
    }

    private Map<String, List<Consumer<MapEditServer>>> awaiting = new HashMap<>();

    private void awaitMapEdit(String name, Consumer<MapEditServer> consumer) {
        MapEditServer server = getMapEdit(name);
        if (server != null) {
            consumer.accept(server);
            return;
        }

        lock.lock();
        awaiting.computeIfAbsent(name, k -> new ArrayList<>()).add(consumer);
        lock.unlock();
    }

    private void addMapEdit(MapEditServer server) {
        lock.lock();
        this.mapEditByName.put(server.serverInfo.name, server);

        if (awaiting.containsKey(server.serverInfo.name)) {
            List<Consumer<MapEditServer>> w = awaiting.remove(server.serverInfo.name);
            for (Consumer<MapEditServer> consumer : w) {
                try {
                    consumer.accept(server);
                } catch (Exception e) {
                    logger.error("MapEdit await error", e);
                }
            }
        }
        lock.unlock();
    }

    @MasterRequestSubscription
    private void onIdentify(ServerConnection connection, RequestIdentifyMapedit request) {
        logger.info("Received MapEdit identification: " + request.serverInfo + " with map: " + request.map);

        HypixelMap map = MasterControl.getInstance().mapManager.getMap(request.map);

        MapEditServer mapEditServer = new MapEditServer(connection, request.serverInfo, request.serverState, map);
        connection.parent = mapEditServer;

        addMapEdit(mapEditServer);

        ServerIdentifyEvent event = new ServerIdentifyEvent(ServerType.MAP_EDIT, mapEditServer);
        MasterEvents.getInstance().publish(event);
    }

    @MasterEventHandler
    public void onServerDisconnect(ServerDisconnectEvent ev) {
        if (ev.server instanceof MapEditServer) {
            logger.debug("MapEdit disconnected " + ev.server.serverInfo.name);
            lock.lock();
            mapEditByName.remove(ev.server.serverInfo.name);
            lock.unlock();
        }
    }
}
