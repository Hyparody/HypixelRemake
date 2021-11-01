package net.hypixel.network.master.lobby;

import net.hypixel.network.base.connection.packet.balance.request.RequestLobbyAssignment;
import net.hypixel.network.base.connection.packet.balance.request.RequestUpdatePlayerCount;
import net.hypixel.network.base.connection.packet.balance.response.ResponseLobbyAssignment;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyLobby;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.event.MasterEventHandler;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.event.ServerDisconnectEvent;
import net.hypixel.network.master.event.ServerIdentifyEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

public class MasterLobbyManager {
    public Logger logger = LoggerFactory.getLogger("MasterLobbyManager");

    private final Map<GameType, Set<Lobby>> lobbies = new HashMap<>();
    private final Map<String, Lobby> byName = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    public MasterLobbyManager() {
        MasterRequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, MasterLobbyManager.class);
    }

    public void addLobby(Lobby lobby) {
        lock.lock();
        lobbies.putIfAbsent(lobby.type, new HashSet<>());
        lobbies.get(lobby.type).add(lobby);
        byName.put(lobby.serverInfo.name, lobby);
        lock.unlock();
    }

    public void removeLobby(String name) {
        lock.lock();
        Lobby lobby = byName.remove(name);
        if(lobby != null) {
            lobbies.putIfAbsent(lobby.type, new HashSet<>());
            lobbies.get(lobby.type).remove(lobby);
        }
        lock.unlock();
    }

    public Lobby getLobby(String name) {
        lock.lock();
        Lobby lobby = byName.get(name);
        lock.unlock();
        return lobby;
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

    public Set<Lobby> getLobbies() {
        lock.lock();
        Set<Lobby> set = new HashSet<>(byName.values());
        lock.unlock();
        return set;
    }

    @MasterRequestSubscription
    private void onIdentify(ServerConnection connection, RequestIdentifyLobby request) {
        logger.info("Received Lobby identification: " + request.serverInfo + " with type: " + request.type);

        Lobby lobby = new Lobby(request.serverInfo, request.type, connection, request.serverState);
        connection.parent = lobby;
        addLobby(lobby);

        ServerIdentifyEvent event = new ServerIdentifyEvent(ServerType.LOBBY, lobby);
        MasterEvents.getInstance().publish(event);
    }

    @MasterRequestSubscription
    private void onUpdatePlayerCount(Lobby lobby, RequestUpdatePlayerCount request) {
        logger.debug("Received player count update for " + lobby.serverInfo.name + ": " + request.count);
        lobby.capacityManager.setNumPlayers(request.count);
    }

    @MasterRequestSubscription
    private void onRequestLobbyAssignment(Server server, RequestLobbyAssignment request) {
        GameType type = request.gameType;

        Lobby minLobby = null;
        int min = Integer.MAX_VALUE;

        for (Lobby lobby : getLobbies(type)) {
            if (minLobby == null || lobby.capacityManager.getNumPlayers() < min) {
                minLobby = lobby;
                min = lobby.capacityManager.getNumPlayers();
            }
        }

        server.getConnection().respond(request.reqId, new ResponseLobbyAssignment(minLobby == null ? null : minLobby.serverInfo));
    }

    @MasterEventHandler
    private void onDisconnect(ServerDisconnectEvent event) {
        if (event.server instanceof Lobby) {
            logger.debug("Lobby disconnected " + event.server.serverInfo.name);
            removeLobby(event.server.serverInfo.name);
        }
    }
}
