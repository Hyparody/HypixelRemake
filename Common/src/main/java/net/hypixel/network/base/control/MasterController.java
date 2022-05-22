package net.hypixel.network.base.control;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.connection.HyConnection;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.packet.balance.request.*;
import net.hypixel.network.packet.balance.response.*;
import net.hypixel.network.packet.basic.request.RequestGetServer;
import net.hypixel.network.packet.basic.request.RequestIdentifyLobby;
import net.hypixel.network.packet.basic.request.RequestIdentifyServerManager;
import net.hypixel.network.packet.basic.response.EmptyResponse;
import net.hypixel.network.packet.basic.response.ResponseGetServer;
import net.hypixel.network.packet.basic.response.ResponseIdentifyLobby;
import net.hypixel.network.packet.basic.response.ResponseIdentifyServerManager;
import net.hypixel.network.packet.database.request.RequestPlayerData;
import net.hypixel.network.packet.database.request.RequestTrackPlayerData;
import net.hypixel.network.packet.database.request.RequestUntrackPlayerData;
import net.hypixel.network.packet.database.response.ResponsePlayerData;
import net.hypixel.network.packet.database.response.ResponseTrackPlayerData;
import net.hypixel.network.packet.goliath.request.RequestGoliathLogin;
import net.hypixel.network.packet.goliath.request.RequestSearchPlayer;
import net.hypixel.network.packet.goliath.response.ResponseGoliathLogin;
import net.hypixel.network.packet.goliath.response.ResponseSearchPlayer;
import net.hypixel.network.packet.instance.request.RequestUpdateGameState;
import net.hypixel.network.packet.map.request.RequestMap;
import net.hypixel.network.packet.map.request.RequestMapEdit;
import net.hypixel.network.packet.map.request.RequestSaveMap;
import net.hypixel.network.packet.map.response.ResponseMap;
import net.hypixel.network.packet.master.request.RequestMasterCommand;
import net.hypixel.network.packet.master.request.RequestMasterCommandTabComplete;
import net.hypixel.network.packet.master.request.RequestRedirect;
import net.hypixel.network.packet.master.response.ResponseMasterCommandTabComplete;
import net.hypixel.network.packet.party.request.*;
import net.hypixel.network.packet.party.response.*;
import net.hypixel.network.packet.player.request.RequestPlayerById;
import net.hypixel.network.packet.player.request.RequestPlayerByIdBulk;
import net.hypixel.network.packet.player.request.RequestPlayerByName;
import net.hypixel.network.packet.player.request.RequestPlayerByNameBulk;
import net.hypixel.network.packet.player.response.ResponsePlayer;
import net.hypixel.network.packet.player.response.ResponsePlayerBulk;
import net.hypixel.network.packet.playercount.request.RequestNetworkCount;
import net.hypixel.network.packet.playercount.response.ResponseNetworkCount;
import net.hypixel.network.packet.proxy.request.*;
import net.hypixel.network.packet.proxy.response.ResponseGetPlayerServer;
import net.hypixel.network.packet.proxy.response.ResponseMovePlayer;
import net.hypixel.network.packet.proxy.response.ResponsePlayerJoin;
import net.hypixel.network.packet.proxy.response.ResponsePlayerLogin;
import net.hypixel.network.packet.servermanager.request.RequestGetJar;
import net.hypixel.network.packet.servermanager.request.RequestUpdateServerManager;
import net.hypixel.network.packet.servermanager.request.RequestVerifyJar;
import net.hypixel.network.packet.servermanager.response.ResponseGetJar;
import net.hypixel.network.packet.servermanager.response.ResponseUpdateServerManager;
import net.hypixel.network.packet.servermanager.response.ResponseVerifyJar;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class MasterController {

    public HyConnection connection;

    public MasterController(HyConnection connection) {
        this.connection = connection;
    }

    // Balance
    public CompletableFuture<ResponseLobbyAssignment> assignLobby(GameType type) {
        return action(new RequestLobbyAssignment(type));
    }
    public CompletableFuture<ResponseAssignJoinServer> assignJoinServer(UUID playerId) {
        return action(new RequestAssignJoinServer(playerId));
    }
    public CompletableFuture<ResponseSendLastMini> sendLastMini(UUID player) {
        return action(new RequestSendLastMini(player));
    }

    //Map data
    public CompletableFuture<ResponseMap> getMap(String name) {
        return action(new RequestMap(name));
    }

    // Basic
    public CompletableFuture<ResponseGetServer> getServer(String name) {
        return action(new RequestGetServer(name));
    }

    public CompletableFuture<ResponseIdentifyServerManager> identifyServerManager(ServerType type, int capacity, ServerState state) {
        return action(new RequestIdentifyServerManager(type, capacity, state));
    }
    public CompletableFuture<ResponseIdentifyLobby> identifyLobby(ServerInfo info, GameType type, ServerState state, String map) {
        return action(new RequestIdentifyLobby(info, type, state, map));
    }
    public CompletableFuture<Void> updatePlayerCount(int playerCount, List<UUID> joins) {
        return actionNoResponse(new RequestUpdatePlayerCount(playerCount, joins));
    }
    public CompletableFuture<Void> updatePlayerServer(UUID playerId) {
        return actionNoResponse(new RequestUpdatePlayerServer(playerId));
    }

    //Player
    public CompletableFuture<ResponsePlayerLogin> canPlayerLogin(UUID playerId, String name) {
        return action(new RequestPlayerLogin(playerId, name));
    }
    public CompletableFuture<ResponsePlayerJoin> playerJoin(UUID playerId, String name) {
        return action(new RequestPlayerJoin(playerId, name));
    }
    public CompletableFuture<Void> playerQuit(UUID playerId) {
        return actionNoResponse(new RequestPlayerQuit(playerId));
    }
    public CompletableFuture<Void> playerJoinBulk(Map<UUID, String> players) {
        return actionNoResponse(new RequestPlayerJoinBulk(players));
    }
    public CompletableFuture<ResponsePlayerData> playerData(UUID player, boolean track) {
        return action(new RequestPlayerData(player, track));
    }
    public CompletableFuture<ResponseTrackPlayerData> trackPlayerData(UUID player) {
        return action(new RequestTrackPlayerData(player));
    }
    public CompletableFuture<ResponseTrackPlayerData> untrackPlayerData(UUID player) {
        return action(new RequestUntrackPlayerData(player));
    }

    public CompletableFuture<ResponseMovePlayer> movePlayerServer(UUID player, ServerInfo server) {
        return action(new RequestMovePlayerServer(player, server));
    }
    public CompletableFuture<ResponseGetPlayerServer> getPlayerServer(UUID player) {
        return action(new RequestGetPlayerServer(player));
    }

    public CompletableFuture<ResponsePlayer> playerLookup(UUID player, List<String> requestedValues) {
        return action(new RequestPlayerById(player, requestedValues));
    }
    public CompletableFuture<ResponsePlayer> playerLookup(String playerName, List<String> requestedValues) {
        return action(new RequestPlayerByName(playerName, requestedValues));
    }
    public CompletableFuture<ResponsePlayerBulk> playerLookupBulk(List<UUID> players, List<String> requestedValues) {
        return action(new RequestPlayerByIdBulk(players, requestedValues));
    }
    public CompletableFuture<ResponsePlayerBulk> playerLookupByNameBulk(List<String> players, List<String> requestedValues) {
        return action(new RequestPlayerByNameBulk(players, requestedValues));
    }

    // Server Listing
    public CompletableFuture<ResponseListLobbies> listLobbiesByType(GameType gameType) {
        return action(new RequestListLobbiesByType(gameType));
    }

    //Match making
    public CompletableFuture<Void> enterMatchMaker(int capacity, int currPlayers) {
        return actionNoResponse(new RequestEnterMatchMaker(capacity, currPlayers));
    }
    public CompletableFuture<Void> exitMatchMaker() {
        return actionNoResponse(new RequestExitMatchMaker());
    }
    public CompletableFuture<Void> updateGameState(GameState state) {
        return actionNoResponse(new RequestUpdateGameState(state));
    }
    public CompletableFuture<ResponseQueuePlayer> queuePlayer(UUID player, GameMode mode) {
        return action(new RequestQueuePlayer(player, mode));
    }
    public CompletableFuture<Void> dequeuePlayer(UUID player) {
        return actionNoResponse(new RequestDequeuePlayer(player));
    }

    //Party
    public CompletableFuture<ResponsePartyInvite> partyInvite(UUID inviter, UUID player) {
        return partyInvite(null, inviter, player);
    }
    public CompletableFuture<ResponsePartyInvite> partyInvite(UUID partyId, UUID inviter, UUID player) {
        return action(new RequestPartyInvite(partyId, inviter, player));
    }
    public CompletableFuture<ResponsePartyInvite> partyInviteOrCreate(UUID inviter, UUID player) {
        return action(new RequestPartyInvite(null, inviter, player, true));
    }
    public CompletableFuture<ResponsePartyJoin> partyJoin(UUID player, UUID partyIdOrPlayerId, boolean force) {
        return action(new RequestPartyJoin(partyIdOrPlayerId, player, force));
    }
    public CompletableFuture<Void> partyKick(UUID player, UUID initiator) {
        return partyLeave(player, initiator, true);
    }
    public CompletableFuture<Void> partyLeave(UUID player, UUID initiator, boolean kick) {
        return actionNoResponse(new RequestPartyLeave(player, initiator, kick));
    }
    public CompletableFuture<ResponsePartyById> partyById(UUID partyId) {
        return action(new RequestPartyById(partyId));
    }
    public CompletableFuture<ResponsePartyByPlayer> partyByPlayer(UUID playerId) {
        return action(new RequestPartyByPlayer(playerId));
    }

    // ServerManager
    public CompletableFuture<ResponseUpdateServerManager> updateServerManager(int hash) {
        return action(new RequestUpdateServerManager(hash));
    }
    public CompletableFuture<ResponseVerifyJar> verifyExecutable(String path, int hashCode) {
        return action(new RequestVerifyJar(path, hashCode));
    }
    public CompletableFuture<ResponseGetJar> getExecutable(String path) {
        return action(new RequestGetJar(path));
    }

    // Playercount
    public CompletableFuture<ResponseNetworkCount> networkCount() {
        return action(new RequestNetworkCount());
    }

    // Goliath
    public CompletableFuture<ResponseGoliathLogin> goliathLogin(String username, String password) {
        return action(new RequestGoliathLogin(username, password));
    }
    public CompletableFuture<ResponseSearchPlayer> searchPlayer(String query) {
        return action(new RequestSearchPlayer(query));
    }

    // Master
    public CompletableFuture<Void> masterCommand(UUID player, String cmd) {
        return actionNoResponse(new RequestMasterCommand(player, cmd));
    }
    public CompletableFuture<ResponseMasterCommandTabComplete> masterCommandTabComplete(UUID player, String cmd) {
        return action(new RequestMasterCommandTabComplete(player, cmd));
    }

    public <T extends ConnResponse> CompletableFuture<T> redirect(String target, ConnRequest req) {
        return action(new RequestRedirect(target, req, true));
    }
    public CompletableFuture<Void> redirectNoResponse(String target, ConnRequest req) {
        return actionNoResponse(new RequestRedirect(target, req, false));
    }

    // Map
    public CompletableFuture<Void> mapEdit(String map, UUID player) {
        return actionNoResponse(new RequestMapEdit(map, player));
    }
    public CompletableFuture<EmptyResponse> saveMap(String mapName, byte[] mapData) {
        return action(new RequestSaveMap(mapName, mapData));
    }

    @SuppressWarnings("unchecked")
    private <T extends ConnResponse> CompletableFuture<T> action(ConnRequest request) {
        CompletableFuture<T> ret = new CompletableFuture<>();
        connection.request(request.setCallback((response) -> ret.complete((T) response)));
        return ret;
    }
    private CompletableFuture<Void> actionNoResponse(ConnRequest request) {
        CompletableFuture<Void> ret = CompletableFuture.completedFuture(null);
        connection.request(request);
        return ret;
    }
}
