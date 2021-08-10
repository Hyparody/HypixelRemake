package net.hypixel.network.master.lobby;

import net.hypixel.network.base.connection.packet.basic.RequestIdentifyLobby;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.connection.ServerConnection;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class MasterLobbyManager {
    private final Map<GameType, Set<Lobby>> lobbies = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    public MasterLobbyManager() {
        RequestSubscriptions.getInstance().subscribe(this);
    }

    public void addLobby(Lobby lobby) {
        lock.lock();
        lobbies.putIfAbsent(lobby.type, new HashSet<>());
        lobbies.get(lobby.type).add(lobby);
        lock.unlock();
    }

    public void removeLobby(Lobby lobby) {
        lock.lock();
        lobbies.putIfAbsent(lobby.type, new HashSet<>());
        lobbies.get(lobby.type).remove(lobby);
        lock.unlock();
    }

    public Set<Lobby> getLobbies(GameType type) {
        lock.lock();
        Set<Lobby> set;
        if (lobbies.get(type) == null) {
            set = new HashSet<>();
        } else {
            set = new HashSet<>(lobbies.get(type));
        }
        lock.unlock();
        return set;
    }

    @RequestSubscription
    private void onIdentify(ServerConnection connection, RequestIdentifyLobby request) {
        Lobby lobby = new Lobby(request.serverInfo, request.type, connection, request.serverState);
        connection.parent = lobby;
        addLobby(lobby);

        System.out.println("Lobby joined - type: " + request.type);
    }
}
