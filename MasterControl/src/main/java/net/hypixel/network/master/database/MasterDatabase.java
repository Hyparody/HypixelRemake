package net.hypixel.network.master.database;

import com.mongodb.MongoCredential;
import net.hypixel.network.base.connection.packet.database.request.RequestPlayerData;
import net.hypixel.network.base.connection.packet.database.request.RequestTrackPlayerData;
import net.hypixel.network.base.connection.packet.database.request.RequestUntrackPlayerData;
import net.hypixel.network.base.connection.packet.database.request.RequestUpdatePlayerData;
import net.hypixel.network.base.connection.packet.database.response.ResponsePlayerData;
import net.hypixel.network.base.connection.packet.database.response.ResponseTrackPlayerData;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.event.MasterEventHandler;
import net.hypixel.network.master.event.ServerDisconnectEvent;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;
import net.ultragrav.serializer.JsonMeta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MasterDatabase {
    private Logger logger = LoggerFactory.getLogger("MasterDatabase");

    public HypixelDatabase database;
    public ExecutorService service = Executors.newCachedThreadPool();

    public MasterDatabase() {
        MasterRequestSubscriptions.getInstance().subscribe(this);
        logger.debug("Creating HypMongo");
        database = new HypMongo(MongoCredential.createCredential("hyptest", "hyparody", "hyptestpass".toCharArray())); //TODO credentials/remote
        logger.debug("Connecting to database...");
        database.init("127.0.0.1", 27017);
        logger.info("Connected to database.");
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
    private void onRequestPlayerData(Server server, RequestPlayerData request) {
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
    private void onTrackPlayerData(Server server, RequestTrackPlayerData request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player != null) {
            player.trackingUpdates.add(server);
        }
        // If the player was null, we cannot track their data, so return false
        server.connection.respond(request.reqId, new ResponseTrackPlayerData(request.player, player != null));
    }

    @MasterRequestSubscription
    private void onUntrackPlayerData(Server server, RequestUntrackPlayerData request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player != null) {
            player.trackingUpdates.remove(server);
        }
        // If the player was null, we cannot track their data, so return false
        server.connection.respond(request.reqId, new ResponseTrackPlayerData(request.player, false));
    }

    @MasterRequestSubscription
    private void onRequestUpdatePlayerData(Server sender, RequestUpdatePlayerData request) {
        logger.debug("Received PlayerData update request for " + request.player + ", changes: " + request.reduced.toString());
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player != null) {
            player.data.putAll(request.reduced, false);

            player.trackingUpdates.forEach(server -> {
                server.connection.request(request);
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

    @MasterEventHandler
    public void onDisconnect(ServerDisconnectEvent ev) {
        // When a server disconnects it can no longer track updates
        for (MasterPlayer player : MasterControl.getInstance().proxyManager.playerManager.getPlayers()) {
            player.trackingUpdates.remove(ev.server);
        }
    }
}
