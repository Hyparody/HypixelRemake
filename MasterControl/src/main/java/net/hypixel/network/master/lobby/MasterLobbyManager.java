package net.hypixel.network.master.lobby;

import net.hypixel.network.base.connection.packet.balance.request.RequestLobbyAssignment;
import net.hypixel.network.base.connection.packet.balance.request.RequestUpdatePlayerCount;
import net.hypixel.network.base.connection.packet.balance.response.ResponseLobbyAssignment;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyLobby;
import net.hypixel.network.base.connection.packet.basic.response.ResponseIdentifyLobby;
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

    private final Map<GameType, LobbyManager> lobbies = new HashMap<>();
    private final Map<String, Lobby> byName = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    public MasterLobbyManager() {
        MasterRequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, MasterLobbyManager.class);
    }

    public int addLobby(Lobby lobby) {
        lock.lock();
        lobbies.putIfAbsent(lobby.type, new LobbyManager(lobby.type));
        int index = lobbies.get(lobby.type).addLobby(lobby);
        byName.put(lobby.serverInfo.name, lobby);
        lock.unlock();
        return index;
    }

    public void removeLobby(String name) {
        lock.lock();
        Lobby lobby = byName.remove(name);
        if (lobby != null) {
            getLobbyManager(lobby.type).removeLobby(lobby);
        }
        lock.unlock();
    }

    public Lobby getLobby(String name) {
        lock.lock();
        Lobby lobby = byName.get(name);
        lock.unlock();
        return lobby;
    }

    public LobbyManager getLobbyManager(GameType type) {
        lock.lock();
        lobbies.putIfAbsent(type, new LobbyManager(type));
        LobbyManager manager = lobbies.get(type);
        lock.unlock();
        return manager;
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
        int id = addLobby(lobby);
        connection.respond(request.reqId, new ResponseIdentifyLobby(id));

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

        for (Lobby lobby : getLobbyManager(type).getLobbies()) {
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
