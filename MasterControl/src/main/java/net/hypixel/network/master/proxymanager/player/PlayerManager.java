package net.hypixel.network.master.proxymanager.player;

import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.RequestMaker;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.event.*;
import net.hypixel.network.master.proxymanager.Proxy;
import net.hypixel.network.master.scheduler.MasterScheduler;
import net.hypixel.network.packet.balance.request.RequestAssignJoinServer;
import net.hypixel.network.packet.balance.request.RequestUpdatePlayerServer;
import net.hypixel.network.packet.balance.response.ResponseAssignJoinServer;
import net.hypixel.network.packet.master.request.RequestMasterCommand;
import net.hypixel.network.packet.master.request.RequestMasterCommandTabComplete;
import net.hypixel.network.packet.master.response.ResponseMasterCommandTabComplete;
import net.hypixel.network.packet.player.request.RequestPlayerById;
import net.hypixel.network.packet.player.request.RequestPlayerByIdBulk;
import net.hypixel.network.packet.player.request.RequestPlayerByName;
import net.hypixel.network.packet.player.request.RequestPlayerByNameBulk;
import net.hypixel.network.packet.player.response.ResponsePlayer;
import net.hypixel.network.packet.player.response.ResponsePlayerBulk;
import net.hypixel.network.packet.playercount.request.RequestNetworkCount;
import net.hypixel.network.packet.playercount.response.ResponseNetworkCount;
import net.hypixel.network.packet.proxy.request.RequestPlayerJoin;
import net.hypixel.network.packet.proxy.request.RequestPlayerJoinBulk;
import net.hypixel.network.packet.proxy.request.RequestPlayerQuit;
import net.hypixel.network.packet.proxy.response.ResponsePlayerJoin;
import net.hypixel.player.BasePlayerInfo;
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

    // Player lookup maps
    private final Map<UUID, MasterPlayer> byId = new ConcurrentHashMap<>();
    private final Map<String, MasterPlayer> byName = new ConcurrentHashMap<>();

    // Player currently being loaded
    private final Map<UUID, CompletableFuture<MasterPlayer>> loading = new ConcurrentHashMap<>();
    private final ExecutorService service = Executors.newCachedThreadPool();

    // Player / Server Index
    private final ReentrantLock psIndexLock = new ReentrantLock();
    private final Map<MasterPlayer, Server> playerServerIndex = new HashMap<>();
    private final Map<Server, Set<MasterPlayer>> serverPlayerIndex = new HashMap<>();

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
    public CompletableFuture<MasterPlayer> playerJoin(Proxy proxy, UUID id, String name) {
        CompletableFuture<MasterPlayer> future = new CompletableFuture<>();
        loading.put(id, future);

        //Submit a task to load their player data.
        service.submit(() -> {

            logger.debug("Loading player data for: " + id);
            //Ask the database to load it for us.
            JsonMeta meta = MasterControl.getInstance().database.loadPlayerDataSync(id);
            logger.debug("PlayerData obtained: " + meta.toString());

            if (!meta.has("playername") || !name.equals(meta.get("playername"))) {
                // Add playername to data
                meta.set("playername", name);
                MasterControl.getInstance().database.database.upsertPlayerData(id, new JsonMeta()
                        .set("playername", name));
            }

            //Create player.
            MasterPlayer player = new MasterPlayer(id, name, proxy, meta);

            MasterScheduler.getInstance().synchronize(() -> {

                if (loading.containsKey(player.id)) {

                    //Add to lookup maps BEFORE removing it from loading, as the player must be
                    //findable somewhere at all times.
                    if (byId.putIfAbsent(player.id, player) == null) {
                        byName.put(player.name, player);
                    }

                    //Remove from loading.
                    loading.remove(player.id);
                    logger.debug("Player creation complete!");

                    //Call Event
                    PlayerJoinServerEvent event = new PlayerJoinServerEvent(player);
                    MasterEvents.getInstance().publish(event);
                }
                future.complete(player);
            });
        });
        return future;
    }

    public void setPlayerServer(MasterPlayer player, Server server) {
        psIndexLock.lock();
        try {
            //Remove from current.
            Server current = playerServerIndex.get(player);
            if (current != null) {
                if (serverPlayerIndex.containsKey(current)) {
                    serverPlayerIndex.get(current).remove(player);
                }
            }

            playerServerIndex.put(player, server);
            serverPlayerIndex.computeIfAbsent(server, k -> ConcurrentHashMap.newKeySet()).add(player);
        } finally {
            psIndexLock.unlock();
        }
        //Call event.
        PlayerServerSetEvent event = new PlayerServerSetEvent(player, server);
        MasterEvents.getInstance().publish(event);
    }

    public Server getPlayerServer(MasterPlayer player) {
        psIndexLock.lock();
        try {
            return playerServerIndex.get(player);
        } finally {
            psIndexLock.unlock();
        }
    }

    public Set<MasterPlayer> getServerPlayers(Server server) {
        psIndexLock.lock();
        try {
            return serverPlayerIndex.getOrDefault(server, Collections.emptySet());
        } finally {
            psIndexLock.unlock();
        }
    }


    //
    // Events
    //

    @MasterRequestSubscription
    private void playerJoin(Proxy proxy, RequestPlayerJoin request) {
        logger.debug("Received player join from proxy: " + proxy.getName() + ", {id=" + request.id + ", name=" + request.name + "}");
        playerJoin(proxy, request.id, request.name).thenAccept(pl -> {
            try {
                // Find a good server.
                Server assignedServer = pl.getLastMiniAssigned();

                if (assignedServer == null) {
                    assignedServer = MasterControl.getInstance().lobbyManager.getLobbyAssignment(pl.getLastLobby());
                }

                // Return PlayerData
                proxy.connection.respond(request.reqId, new ResponsePlayerJoin(pl.data, assignedServer == null ? null : assignedServer.getServerInfo()));

                // Proxy tracks updates
                pl.trackingUpdates.add(proxy);
            } catch (Exception e) {
                logger.error("Error while assigning server", e);
            }
        });
    }

    @MasterRequestSubscription
    private void onAssignJoinServer(RequestMaker sender, RequestAssignJoinServer request) {
        MasterPlayer player = getPlayer(request.getId());
        if (player == null) {
            logger.warn("Received assign join server request for unknown player: " + request.getName());
            return;
        }

        Server assignedServer = player.getLastMiniAssigned();
        if (assignedServer == null) {
            assignedServer = MasterControl.getInstance().lobbyManager.getLobbyAssignment(player.getLastLobby());
        }

        sender.respond(request.reqId, new ResponseAssignJoinServer(assignedServer == null ? null : assignedServer.getServerInfo()));
    }

    @MasterRequestSubscription
    private void playerJoin(Proxy proxy, RequestPlayerJoinBulk request) {
        request.players.forEach((id, name) -> playerJoin(proxy, id, name));
    }

    @MasterRequestSubscription
    private void playerLeave(Proxy proxy, RequestPlayerQuit request) {
        MasterPlayer masterPlayer = byId.remove(request.id);
        if (masterPlayer == null) {
            loading.remove(request.id); //Cancel the loading
        } else {
            byName.remove(masterPlayer.name);

            //Call event.
            PlayerQuitServerEvent event = new PlayerQuitServerEvent(masterPlayer);
            MasterEvents.getInstance().publish(event);

            //Remove from ps index.
            psIndexLock.lock();
            try {
                Server server = playerServerIndex.remove(masterPlayer);
                if (server != null) {
                    serverPlayerIndex.get(server).remove(masterPlayer);
                }
            } finally {
                psIndexLock.unlock();
            }
        }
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
        if (request.requestedData != null)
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
    private void byNameBulk(Server server, RequestPlayerByNameBulk request) {
        List<BasePlayerInfo> infoList = new ArrayList<>();
        for (String name : request.names) {
            MasterPlayer player = getPlayer(name);
            if (player == null)
                continue;
            JsonMeta responseData = new JsonMeta();
            request.requestedData.forEach(r -> responseData.set(r, player.data.get(r), false));
            infoList.add(new BasePlayerInfo(player.id, player.name, responseData));
        }
        server.getConnection().respond(request.reqId, new ResponsePlayerBulk(infoList));
    }

    @MasterRequestSubscription
    private void onServerChange(Server server, RequestUpdatePlayerServer request) {
        MasterPlayer player = getPlayer(request.getPlayerId());
        if (player == null) {
            logger.warn("Player not found for player server update: " + request.getPlayerId());
            return;
        }
        setPlayerServer(player, server);
    }

    @MasterRequestSubscription
    private void networkCount(Server server, RequestNetworkCount request) {
        server.getConnection().respond(request.reqId, new ResponseNetworkCount(byId.size()));
    }

    @MasterRequestSubscription
    private void masterCommand(Server server, RequestMasterCommand request) {
        MasterPlayer pl = getPlayer(request.player);
        MasterControl.getInstance().commandManager.processCommand(pl, request.command);
    }

    @MasterRequestSubscription
    private void masterCommandTabComplete(Server server, RequestMasterCommandTabComplete request) {
        MasterPlayer pl = getPlayer(request.player);
        server.connection.respond(request.reqId, new ResponseMasterCommandTabComplete(MasterControl.getInstance().commandManager.tabComplete(pl, request.command)));
    }

    @MasterEventHandler
    private void onServerDisconnect(ServerDisconnectEvent event) {
        //Remove from ps index.
        psIndexLock.lock();
        try {
            Server server = event.server;
            Set<MasterPlayer> players = serverPlayerIndex.remove(server);
            if (players != null) {
                players.forEach(playerServerIndex::remove);
            }
            serverPlayerIndex.remove(server);
        } finally {
            psIndexLock.unlock();
        }
    }
}
