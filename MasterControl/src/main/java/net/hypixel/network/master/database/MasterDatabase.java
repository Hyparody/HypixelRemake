package net.hypixel.network.master.database;

import com.mongodb.MongoCredential;
import net.hypixel.config.master.DBConfig;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.RequestMaker;
import net.hypixel.network.master.database.impl.FlatFileDatabase;
import net.hypixel.network.master.database.impl.HypMongo;
import net.hypixel.network.master.event.MasterEventHandler;
import net.hypixel.network.master.event.ServerDisconnectEvent;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;
import net.hypixel.network.packet.database.request.RequestPlayerData;
import net.hypixel.network.packet.database.request.RequestTrackPlayerData;
import net.hypixel.network.packet.database.request.RequestUntrackPlayerData;
import net.hypixel.network.packet.database.request.RequestUpdatePlayerData;
import net.hypixel.network.packet.database.response.ResponsePlayerData;
import net.hypixel.network.packet.database.response.ResponseTrackPlayerData;
import net.hypixel.network.packet.goliath.request.RequestSearchPlayer;
import net.hypixel.network.packet.goliath.response.ResponseSearchPlayer;
import net.hypixel.util.FileUtil;
import net.hypixel.util.Pair;
import net.ultragrav.serializer.JsonMeta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MasterDatabase {
    public HypixelDatabase database;
    public ExecutorService service = Executors.newCachedThreadPool();
    private Logger logger = LoggerFactory.getLogger("MasterDatabase");

    public MasterDatabase() {
        MasterRequestSubscriptions.getInstance().subscribe(this);
        logger.debug("Loading database config...");
        File dbCfg = new File("db.json");
        DBConfig config;
        if (dbCfg.exists()) {
            config = FileUtil.readObjectJson(dbCfg, DBConfig.class);
        } else {
            logger.debug("No config found, defaulting to flatfile.");
            config = new DBConfig(DBConfig.DBType.FLATFILE);
            try {
                dbCfg.createNewFile();
                FileUtil.saveObjectJson(dbCfg, config);
            } catch (IOException e) {
                logger.error("Error while saving db config!", e);
            }
        }
        this.database = switch (config.databaseType) {
            case FLATFILE -> new FlatFileDatabase(new File("database"));
            case MONGO -> new HypMongo(MongoCredential.createCredential(
                    config.auth.get("username"),
                    config.auth.get("database"),
                    config.auth.<String>get("password").toCharArray()
            ));
        };

        this.database.init(config.ip, config.port);
        logger.info("Connected to database.");
    }

    public void end() {
        this.service.shutdown();
        this.database.close();
    }

    public CompletableFuture<JsonMeta> loadPlayerData(UUID player) {
        CompletableFuture<JsonMeta> future = new CompletableFuture<>();
        service.submit(() -> {
            future.complete(loadPlayerDataSync(player));
        });
        return future;
    }

    public JsonMeta loadPlayerDataSync(UUID player) {
        JsonMeta meta = database.getPlayerData(player);
        if (meta == null) {
            meta = new JsonMeta();
            database.upsertPlayerData(player, meta);
        }
        return meta;
    }

    @MasterRequestSubscription
    private void onRequestPlayerData(RequestMaker server, RequestPlayerData request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player != null) {
            ResponsePlayerData response = new ResponsePlayerData(player.data);
            server.getConnection().respond(request.reqId, response);

            if (request.track) {
                player.trackingUpdates.add(server);
            }
        } else {
            loadPlayerData(request.player).thenAccept((data) -> {
                ResponsePlayerData response = new ResponsePlayerData(data);
                server.getConnection().respond(request.reqId, response);
            });
        }
    }

    @MasterRequestSubscription
    private void onTrackPlayerData(RequestMaker server, RequestTrackPlayerData request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player != null) {
            player.trackingUpdates.add(server);
        }
        // If the player was null, we cannot track their data, so return false
        server.getConnection().respond(request.reqId, new ResponseTrackPlayerData(request.player, player != null));
    }

    @MasterRequestSubscription
    private void onUntrackPlayerData(RequestMaker server, RequestUntrackPlayerData request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player != null) {
            player.trackingUpdates.remove(server);
        }
        // If the player was null, we cannot track their data, so return false
        server.getConnection().respond(request.reqId, new ResponseTrackPlayerData(request.player, false));
    }

    @MasterRequestSubscription
    private void onRequestUpdatePlayerData(RequestMaker sender, RequestUpdatePlayerData request) {
        logger.debug("Received PlayerData update request from " + sender.getName() + " for " + request.player + ", changes: " + request.reduced.toString());
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player != null) {
            player.data.putAll(request.reduced, false);

            player.trackingUpdates.forEach(server -> {
                server.getConnection().request(request);
            });
        } else {
            CompletableFuture<MasterPlayer> future = MasterControl.getInstance().proxyManager.playerManager.getLoadedOrLoadingPlayer(request.player);
            if (future != null) {
                future.thenAccept(masterPlayer -> {
                    masterPlayer.data.putAll(request.reduced, false);
                    // Don't forward updates since the MasterPlayer instance does not exist
                });
            }
        }
        service.submit(() -> database.upsertPlayerData(request.player, request.reduced)); //Possibly change to setting data when player logs off (if they're online)
    }

    @MasterRequestSubscription
    public void onSearchPlayer(RequestMaker requestMaker, RequestSearchPlayer req) {
        logger.debug("Received searchPlayer request: " + req.getSearch());
        service.submit(() -> {
            try {
                List<Pair<UUID, String>> results = database.searchPlayers(req.getSearch());

                requestMaker.respond(req.reqId, new ResponseSearchPlayer(results));
            } catch(Exception e) {
                e.printStackTrace();
            }
        });
    }

    @MasterEventHandler
    public void onDisconnect(ServerDisconnectEvent ev) {
        // When a server disconnects it can no longer track updates
        for (MasterPlayer player : MasterControl.getInstance().proxyManager.playerManager.getPlayers()) {
            player.trackingUpdates.remove(ev.server);
        }
    }
}
