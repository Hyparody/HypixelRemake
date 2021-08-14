package net.hypixel.network.master.proxymanager.player;

import net.hypixel.network.base.connection.packet.database.response.ResponsePlayerData;
import net.hypixel.network.base.connection.packet.player.request.RequestPlayerById;
import net.hypixel.network.base.connection.packet.player.request.RequestPlayerByIdBulk;
import net.hypixel.network.base.connection.packet.player.request.RequestPlayerByName;
import net.hypixel.network.base.connection.packet.player.response.ResponsePlayer;
import net.hypixel.network.base.connection.packet.player.response.ResponsePlayerBulk;
import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerJoin;
import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerJoinBulk;
import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerQuit;
import net.hypixel.network.base.player.BasePlayerInfo;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.proxymanager.Proxy;
import net.ultragrav.serializer.JsonMeta;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

public class PlayerManager {
    private final ReentrantLock lock = new ReentrantLock(); //For atomicity of players map and loading map
    private final Map<UUID, MasterPlayer> byId = new ConcurrentHashMap<>();
    private final Map<String, MasterPlayer> byName = new ConcurrentHashMap<>();
    private final Map<UUID, CompletableFuture<MasterPlayer>> loading = new ConcurrentHashMap<>();
    private final ExecutorService service = Executors.newCachedThreadPool();

    public PlayerManager() {
        RequestSubscriptions.getInstance().subscribe(this);
    }

    public void addPlayer(MasterPlayer player) {
        byId.put(player.id, player);
        byName.put(player.name, player);
    }

    public Collection<MasterPlayer> getPlayers() {
        return byId.values();
    }

    public void removePlayer(UUID id) {
        MasterPlayer player = byId.remove(id);
        byName.remove(player.name);
    }

    public MasterPlayer getPlayer(UUID id) {
        return byId.get(id);
    }

    public MasterPlayer getPlayer(String name) {
        return byName.get(name);
    }

    public CompletableFuture<MasterPlayer> getLoadedOrLoadingPlayer(UUID id) {
        CompletableFuture<MasterPlayer> future = loading.get(id);
        MasterPlayer loaded;
        if (future == null && (loaded = byId.get(id)) != null) {
            return CompletableFuture.completedFuture(loaded);
        }
        return future;
    }

    public void playerJoin(Proxy proxy, UUID id, String name) {
        CompletableFuture<MasterPlayer> future = new CompletableFuture<>();
        loading.put(id, future);
        service.submit(() -> {
            MasterPlayer player = new MasterPlayer(id, name, proxy);
            player.data = MasterControl.getInstance().database.loadPlayerDataSync(id);

            lock.lock();
            if (loading.containsKey(player.id)) {
                if (byId.putIfAbsent(player.id, player) == null) {
                    byName.put(player.name, player);
                }
                loading.remove(player.id);
            } //Don't load if it was removed from loading
            lock.unlock();

            future.complete(player);
        });
    }

    @RequestSubscription
    private void playerJoin(Proxy proxy, RequestPlayerJoin request) {
        playerJoin(proxy, request.id, request.name);
        loading.get(request.id).thenAccept(pl -> {
            // Return PlayerData
            proxy.connection.respond(request.reqId, new ResponsePlayerData(pl.data));

            // Proxy tracks updates
            pl.trackingUpdates.add(proxy);
        });
    }

    @RequestSubscription
    private void playerJoin(Proxy proxy, RequestPlayerJoinBulk request) {
        request.players.forEach((id, name) -> playerJoin(proxy, id, name));
    }

    @RequestSubscription
    private void playerLeave(Proxy proxy, RequestPlayerQuit request) {
        lock.lock();
        if (byId.remove(request.id) == null) {
            loading.remove(request.id); //Cancel the loading
        }
        byName.remove(request.name);
        lock.unlock();
    }

    @RequestSubscription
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

    @RequestSubscription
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

    @RequestSubscription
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
}
