package net.hypixel.network.master.proxymanager.player;

import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerJoin;
import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerQuit;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.proxymanager.Proxy;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerManager {
    private final Map<UUID, MasterPlayer> players = new ConcurrentHashMap<>();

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


    @RequestSubscription
    private void playerJoin(Proxy proxy, RequestPlayerJoin request) {
        MasterPlayer player = new MasterPlayer(request.id, request.name);
        player.proxy = proxy;
        players.putIfAbsent(player.id, player);
    }

    @RequestSubscription
    private void playerLeave(Proxy proxy, RequestPlayerQuit request) {
        players.remove(request.id);
    }
}
