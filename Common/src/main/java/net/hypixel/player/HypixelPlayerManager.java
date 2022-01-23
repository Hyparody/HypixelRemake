package net.hypixel.player;

import lombok.Getter;
import net.hypixel.network.ServerMasterConnectionManager;
import net.hypixel.network.packet.database.request.RequestUpdatePlayerData;
import net.hypixel.network.packet.database.response.ResponsePlayerData;
import net.hypixel.network.subscriptions.RequestSubscription;
import net.hypixel.network.subscriptions.RequestSubscriptions;
import net.ultragrav.serializer.JsonMeta;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class HypixelPlayerManager<T extends HypixelPlayer> {
    private final Set<HypixelPlayer> saveQueue = new HashSet<>();
    private final ReentrantLock lock = new ReentrantLock();
    private final Map<UUID, T> players = new ConcurrentHashMap<>();

    private final ServerMasterConnectionManager<?> client;

    @Getter
    private final Map<UUID, JsonMeta> loadedData = new ConcurrentHashMap<>();

    public HypixelPlayerManager(ServerMasterConnectionManager<?> client) {
        this.client = client;
        RequestSubscriptions.getInstance().subscribe(this, HypixelPlayerManager.class);
    }

    @RequestSubscription
    public void onUpdatePlayerData(RequestUpdatePlayerData playerData) {
        T player = getPlayer(playerData.player);
        if (player == null) return; // Ignore updates after player leaves
        player.applyUpdatesToData(playerData.reduced);
    }

    public Collection<T> getPlayers() {
        return players.values();
    }

    public void clear() {
        this.players.clear();
    }

    public T getPlayer(UUID id) {
        return players.get(id);
    }

    public void addPlayer(T player) {
        if (player == null) return;
        if (!players.containsKey(player.getId())) {
            players.put(player.getId(), player);
            player.manager = this;
        }
    }

    public void removePlayer(T player) {
        if (player == null) return;
        players.remove(player.getId());
        client.controller.untrackPlayerData(player.getId());
    }

    public void queueSave(HypixelPlayer player) {
        lock.lock();
        saveQueue.add(player);
        lock.unlock();
    }

    public void flushSaveQueue() {
        lock.lock();
        Set<HypixelPlayer> copy = new HashSet<>(saveQueue);
        saveQueue.clear();
        lock.unlock();

        for (HypixelPlayer player : copy) {
            JsonMeta data = player.getAndClearUpdatedData();

            if (client.isOpen()) {
                client.request(new RequestUpdatePlayerData(player.getId(), data));
            }
        }
    }

    public void handleLogin(UUID id) {
        CompletableFuture<ResponsePlayerData> playerDataFuture = client.controller.
                playerData(id, true);

        JsonMeta data = playerDataFuture.join().data;

        loadedData.put(id, data);
    }
    public void handleLoginFail(UUID id) {
        loadedData.remove(id);
    }
    public void handleJoin(T pl) {
        JsonMeta data = loadedData.remove(pl.getId());

        if (data == null)
            throw new IllegalStateException("PROBLEM: No player data was loaded for " + pl.getName() + ".");
        pl.updateData(data);

        addPlayer(pl);
    }
}
