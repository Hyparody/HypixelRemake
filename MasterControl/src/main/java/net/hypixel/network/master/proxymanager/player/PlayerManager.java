package net.hypixel.network.master.proxymanager.player;

import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerJoin;
import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerJoinBulk;
import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerQuit;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.proxymanager.Proxy;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

public class PlayerManager {

    private final ReentrantLock lock = new ReentrantLock(); //For atomicity of players map and loading map
    private final Map<UUID, MasterPlayer> players = new ConcurrentHashMap<>();
    private final Map<UUID, CompletableFuture<MasterPlayer>> loading = new ConcurrentHashMap<>();
    private final ExecutorService service = Executors.newCachedThreadPool();

    public PlayerManager() {
        RequestSubscriptions.getInstance().subscribe(this);
    }

    public void addPlayer(MasterPlayer player) {
        players.put(player.id, player);
    }

    public Collection<MasterPlayer> getPlayers() {
        return players.values();
    }

    public void removePlayer(UUID id) {
        players.remove(id);
    }

    public MasterPlayer getPlayer(UUID id) {
        return players.get(id);
    }

    public CompletableFuture<MasterPlayer> getLoadedOrLoadingPlayer(UUID id) {
        CompletableFuture<MasterPlayer> future = loading.get(id);
        MasterPlayer loaded;
        if (future == null && (loaded = players.get(id)) != null) {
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
            if(loading.containsKey(player.id)) {
                players.putIfAbsent(player.id, player);
                loading.remove(player.id);
            } //Don't load if it was removed from loading
            lock.unlock();

            future.complete(player);
        });
    }

    @RequestSubscription
    private void playerJoin(Proxy proxy, RequestPlayerJoin request) {
        playerJoin(proxy, request.id, request.name);
    }

    @RequestSubscription
    private void playerJoin(Proxy proxy, RequestPlayerJoinBulk request) {
        request.players.forEach((id, name) -> playerJoin(proxy, id, name));
    }

    @RequestSubscription
    private void playerLeave(Proxy proxy, RequestPlayerQuit request) {
        lock.lock();
        if(players.remove(request.id) == null) {
            loading.remove(request.id); //Cancel the loading
        }
        lock.unlock();
    }
}
