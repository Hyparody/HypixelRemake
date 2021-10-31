package net.hypixel.network.master.proxymanager.player;

import net.hypixel.network.base.connection.packet.database.response.ResponsePlayerData;
import net.hypixel.network.base.connection.packet.player.request.RequestPlayerById;
import net.hypixel.network.base.connection.packet.player.request.RequestPlayerByIdBulk;
import net.hypixel.network.base.connection.packet.player.request.RequestPlayerByName;
import net.hypixel.network.base.connection.packet.player.response.ResponsePlayer;
import net.hypixel.network.base.connection.packet.player.response.ResponsePlayerBulk;
import net.hypixel.network.base.connection.packet.playercount.request.RequestNetworkCount;
import net.hypixel.network.base.connection.packet.playercount.response.ResponseNetworkCount;
import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerJoin;
import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerJoinBulk;
import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerQuit;
import net.hypixel.network.base.player.BasePlayerInfo;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.proxymanager.Proxy;
import net.ultragrav.serializer.JsonMeta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

public class PlayerManager {
    private Logger logger = LoggerFactory.getLogger("PlayerManager");

    //Player lookup maps.Z
    private final Map<UUID, MasterPlayer> byId = new ConcurrentHashMap<>();
    private final Map<String, MasterPlayer> byName = new ConcurrentHashMap<>();

    //Player currently being loaded.
    private final Map<UUID, CompletableFuture<MasterPlayer>> loading = new ConcurrentHashMap<>();
    private final ExecutorService service = Executors.newCachedThreadPool();

    //Controls atomicity between lookup maps and loading map.
    private final ReentrantLock playerLoadingLock = new ReentrantLock();

    //

    public PlayerManager() {
        MasterRequestSubscriptions.getInstance().subscribe(this);
    }

    /**
     * Adds a player to the master player list.
     *
     * @param player The player to add.
     */
    public void addPlayer(MasterPlayer player) {
        byId.put(player.id, player);
        byName.put(player.name, player);
    }

    /**
     * Gets a collection of all players in the master player list.
     */
    public Collection<MasterPlayer> getPlayers() {
        return byId.values();
    }

    /**
     * Removes a player from the master player list.
     *
     * @param id The id of the player to remove.
     */
    public void removePlayer(UUID id) {
        MasterPlayer player = byId.remove(id);
        byName.remove(player.name);
    }

    /**
     * Gets a player from the master player list.
     *
     * @param id The id of the player to get.
     */
    public MasterPlayer getPlayer(UUID id) {
        return byId.get(id);
    }

    /**
     * Gets a player from the master player list.
     *
     * @param name The name of the player to get.
     */
    public MasterPlayer getPlayer(String name) {
        return byName.get(name);
    }

    /**
     * Gets a player from the master player list.
     *
     * @param id The id of the player to get.
     */
    public CompletableFuture<MasterPlayer> getLoadedOrLoadingPlayer(UUID id) {
        CompletableFuture<MasterPlayer> future = loading.get(id);
        MasterPlayer loaded;
        if (future == null && (loaded = byId.get(id)) != null) {
            return CompletableFuture.completedFuture(loaded);
        }
        return future;
    }


    /**
     * Called when a player joins the server.
     *
     * @param proxy The proxy that the player is connected through.
     * @param id    The UUID of the player.
     * @param name  The name of the player.
     */
    public void playerJoin(Proxy proxy, UUID id, String name) {
        CompletableFuture<MasterPlayer> future = new CompletableFuture<>();
        loading.put(id, future);

        //Submit a task to load their player data.
        service.submit(() -> {

            logger.debug("Loading playerdata for: " + id);
            //Ask the database to load it for us.
            JsonMeta meta = MasterControl.getInstance().database.loadPlayerDataSync(id);
            logger.debug("PlayerData obtained: " + meta.toString());

            //Create player.
            MasterPlayer player = new MasterPlayer(id, name, proxy, meta);

            //Ensure atomicity between this operation and player leave events.
            playerLoadingLock.lock();
            if (loading.containsKey(player.id)) {

                //Add to lookup maps BEFORE removing it from loading, as the player must be
                //findable somewhere at all times.
                if (byId.putIfAbsent(player.id, player) == null) {
                    byName.put(player.name, player);
                }

                //Remove from loading.
                loading.remove(player.id);
            } //Don't load if it was removed from loading
            playerLoadingLock.unlock();

            logger.debug("Player creation complete!");
            future.complete(player);
        });
    }

    @MasterRequestSubscription
    private void playerJoin(Proxy proxy, RequestPlayerJoin request) {
        //Ensure that the player cannot be removed from loading before we add this callback.
        playerLoadingLock.lock();

        logger.debug("Received player join from proxy: " + proxy.getName() + ", {id=" + request.id + ", name=" + request.name + "}");
        playerJoin(proxy, request.id, request.name);
        loading.get(request.id).thenAccept(pl -> {
            // Return PlayerData
            proxy.connection.respond(request.reqId, new ResponsePlayerData(pl.data));

            // Proxy tracks updates
            pl.trackingUpdates.add(proxy);
        });

        playerLoadingLock.unlock();
    }

    //
    // Events
    //

    @MasterRequestSubscription
    private void playerJoin(Proxy proxy, RequestPlayerJoinBulk request) {
        request.players.forEach((id, name) -> playerJoin(proxy, id, name));
    }

    @MasterRequestSubscription
    private void playerLeave(Proxy proxy, RequestPlayerQuit request) {
        playerLoadingLock.lock();
        MasterPlayer masterPlayer = byId.remove(request.id);
        if (masterPlayer == null) {
            loading.remove(request.id); //Cancel the loading
        } else {
            byName.remove(masterPlayer.name);
        }
        playerLoadingLock.unlock();
    }

    @MasterRequestSubscription
    private void byId(Server server, RequestPlayerById request) {
        MasterPlayer player = getPlayer(request.id);
        if (player == null) {
            server.getConnection().respond(request.reqId, new ResponsePlayer((BasePlayerInfo) null));
            return;
        }

        JsonMeta responseData = new JsonMeta();
        request.requestedData.forEach(r -> responseData.set(r, player.data.get(r), false));

        server.getConnection().respond(request.reqId, new ResponsePlayer(new BasePlayerInfo(player.id, player.name, responseData)));
    }

    @MasterRequestSubscription
    private void byName(Server server, RequestPlayerByName request) {
        MasterPlayer player = getPlayer(request.name);
        if (player == null) {
            server.getConnection().respond(request.reqId, new ResponsePlayer((BasePlayerInfo) null));
            return;
        }

        JsonMeta responseData = new JsonMeta();
        request.requestedData.forEach(r -> responseData.set(r, player.data.get(r), false));

        server.getConnection().respond(request.reqId, new ResponsePlayer(new BasePlayerInfo(player.id, player.name, responseData)));
    }

    @MasterRequestSubscription
    private void byIdBulk(Server server, RequestPlayerByIdBulk request) {
        List<BasePlayerInfo> infoList = new ArrayList<>();
        for (UUID id : request.ids) {
            MasterPlayer player = getPlayer(id);
            if (player == null)
                continue;
            JsonMeta responseData = new JsonMeta();
            request.requestedData.forEach(r -> responseData.set(r, player.data.get(r), false));
            infoList.add(new BasePlayerInfo(player.id, player.name, responseData));
        }
        server.getConnection().respond(request.reqId, new ResponsePlayerBulk(infoList));
    }

    @MasterRequestSubscription
    private void networkCount(Server server, RequestNetworkCount request) {
        server.getConnection().respond(request.reqId, new ResponseNetworkCount(byId.size()));
    }
}
