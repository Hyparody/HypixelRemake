package net.hypixel.network.base.connection.packet;

import net.hypixel.network.base.connection.packet.balance.request.*;
import net.hypixel.network.base.connection.packet.balance.response.ResponseListInstances;
import net.hypixel.network.base.connection.packet.balance.response.ResponseListLobbies;
import net.hypixel.network.base.connection.packet.balance.response.ResponseLobbyAssignment;
import net.hypixel.network.base.connection.packet.balance.response.ResponseQueuePlayer;
import net.hypixel.network.base.connection.packet.basic.request.*;
import net.hypixel.network.base.connection.packet.basic.response.ResponseIdentifyLobby;
import net.hypixel.network.base.connection.packet.basic.response.ResponseIdentifyServerManager;
import net.hypixel.network.base.connection.packet.database.request.RequestPlayerData;
import net.hypixel.network.base.connection.packet.database.request.RequestTrackPlayerData;
import net.hypixel.network.base.connection.packet.database.request.RequestUntrackPlayerData;
import net.hypixel.network.base.connection.packet.database.request.RequestUpdatePlayerData;
import net.hypixel.network.base.connection.packet.database.response.ResponsePlayerData;
import net.hypixel.network.base.connection.packet.database.response.ResponseTrackPlayerData;
import net.hypixel.network.base.connection.packet.goliath.request.RequestGoliathLogin;
import net.hypixel.network.base.connection.packet.goliath.request.RequestIdentifyGoliath;
import net.hypixel.network.base.connection.packet.goliath.response.ResponseGoliathLogin;
import net.hypixel.network.base.connection.packet.map.request.RequestMap;
import net.hypixel.network.base.connection.packet.map.response.ResponseMap;
import net.hypixel.network.base.connection.packet.master.request.RequestMasterCommand;
import net.hypixel.network.base.connection.packet.party.request.*;
import net.hypixel.network.base.connection.packet.party.response.*;
import net.hypixel.network.base.connection.packet.playercount.request.RequestNetworkCount;
import net.hypixel.network.base.connection.packet.playercount.response.ResponseNetworkCount;
import net.hypixel.network.base.connection.packet.proxy.request.*;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseGetPlayerServer;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseListProxies;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseMovePlayer;
import net.hypixel.network.base.connection.packet.proxy.response.ResponsePlayerLogin;
import net.hypixel.network.base.connection.packet.servermanager.request.*;
import net.hypixel.network.base.connection.packet.servermanager.response.*;
import net.hypixel.network.util.Registry;
import net.ultragrav.serializer.*;

public abstract class Packet implements JsonMetaSerializable {
    public static volatile Registry<String, Class<? extends Packet>> REGISTRY = new Registry<>();

    static {
        registerPacket("packet_palette", PacketPalette.class); //Preferably keep at the top

        registerPacket("keep_alive", RequestKeepAlive.class);
        registerPacket("disconnect", RequestDisconnect.class);

        registerPacket("get_server", RequestGetServer.class);

        registerPacket("full_shutdown", RequestFullShutdown.class);
        registerPacket("server_shutdown", RequestServerShutdown.class);

        //Balance
        registerPacket("lobby_assignment", RequestLobbyAssignment.class);
        registerPacket("lobby_assignment_response", ResponseLobbyAssignment.class);
        registerPacket("update_player_server", RequestUpdatePlayerServer.class);

        //Match maker
        registerPacket("match_maker_enter", RequestEnterMatchMaker.class);
        registerPacket("match_maker_exit", RequestExitMatchMaker.class);
        registerPacket("player_count", RequestUpdatePlayerCount.class);
        registerPacket("queue_player", RequestQueuePlayer.class);
        registerPacket("queue_player_response", ResponseQueuePlayer.class);
        registerPacket("dequeue_player", RequestDequeuePlayer.class);

        //Map
        registerPacket("get_map", RequestMap.class);
        registerPacket("map_response", ResponseMap.class);

        //Server Manager
        registerPacket("identify_server_manager", RequestIdentifyServerManager.class);
        registerPacket("response_identify_server_manager", ResponseIdentifyServerManager.class);

        //Server Listing
        registerPacket("list_servermanager_servers", RequestServerManagerListServers.class);
        registerPacket("list_servermanager_servers_response", ResponseServerManagerListServers.class);
        registerPacket("list_proxies", RequestListProxies.class);
        registerPacket("list_proxies_response", ResponseListProxies.class);
        registerPacket("list_instances", RequestListInstances.class);
        registerPacket("list_instances_response", ResponseListInstances.class);
        registerPacket("list_lobbies", RequestListLobbies.class);
        registerPacket("list_lobbies_type", RequestListLobbiesByType.class);
        registerPacket("list_lobbies_response", ResponseListLobbies.class);


        registerPacket("create_server", RequestCreateServer.class);
        registerPacket("create_server_response", ResponseCreateServer.class);
        registerPacket("get_server_capacity", RequestGetCapacity.class);
        registerPacket("server_capacity_response", ResponseGetCapacity.class);
        registerPacket("get_jar", RequestGetJar.class);
        registerPacket("get_jar_response", ResponseGetJar.class);
        registerPacket("verify_jar", RequestVerifyJar.class);
        registerPacket("verify_jar_response", ResponseVerifyJar.class);
        registerPacket("update_server_manager", RequestUpdateServerManager.class);
        registerPacket("update_server_manager_response", ResponseUpdateServerManager.class);

        registerPacket("player_data_get", RequestPlayerData.class);
        registerPacket("player_data_update", RequestUpdatePlayerData.class);
        registerPacket("identify_instance", RequestIdentifyInstance.class);
        registerPacket("identify_proxy", RequestIdentifyProxy.class);
        registerPacket("identify_lobby", RequestIdentifyLobby.class);
        registerPacket("identify_lobby_response", ResponseIdentifyLobby.class);
        registerPacket("player_data_get_response", ResponsePlayerData.class);
        registerPacket("player_data_track", RequestTrackPlayerData.class);
        registerPacket("player_data_untrack", RequestUntrackPlayerData.class);
        registerPacket("player_data_track_response", ResponseTrackPlayerData.class);
        registerPacket("player_server_get", RequestGetPlayerServer.class);
        registerPacket("player_server_get_response", ResponseGetPlayerServer.class);
        registerPacket("move_ps", RequestMovePlayerServer.class);
        registerPacket("move_pp", RequestMovePlayerPlayer.class);
        registerPacket("move_response", ResponseMovePlayer.class);
        registerPacket("afk_player", RequestAfkPlayer.class);
        registerPacket("game_state", RequestUpdateGameState.class);
        registerPacket("player_join", RequestPlayerJoin.class);
        registerPacket("player_join_bulk", RequestPlayerJoinBulk.class);
        registerPacket("player_login", RequestPlayerLogin.class);
        registerPacket("player_login_response", ResponsePlayerLogin.class);
        registerPacket("player_quit", RequestPlayerQuit.class);

        //Parties
        registerPacket("party_create", RequestCreateParty.class);
        registerPacket("party_create_response", ResponseCreateParty.class);
        registerPacket("party_by_id", RequestPartyById.class);
        registerPacket("party_by_id_response", ResponsePartyById.class);
        registerPacket("party_by_player", RequestPartyByPlayer.class);
        registerPacket("party_by_player_response", ResponsePartyByPlayer.class);
        registerPacket("party_join", RequestPartyJoin.class);
        registerPacket("party_join_response", ResponsePartyJoin.class);
        registerPacket("party_leave", RequestPartyLeave.class);
        registerPacket("party_invite", RequestPartyInvite.class);
        registerPacket("party_invite_response", ResponsePartyInvite.class);
        registerPacket("party_join_notice", RequestPartyJoinNotice.class);
        registerPacket("party_leave_notice", RequestPartyLeaveNotice.class);
        registerPacket("party_invite_notice", RequestPartyInviteNotice.class);
        registerPacket("party_by_player_bulk", RequestBulkPartiesByPlayer.class);
        registerPacket("party_chat", RequestPartyChat.class);

        // Player count
        registerPacket("playercount_network", RequestNetworkCount.class);
        registerPacket("playercount_network_response", ResponseNetworkCount.class);

        // Messaging
        registerPacket("player_message", RequestSendPlayerMessage.class);

        // Goliath
        registerPacket("goliath_identify", RequestIdentifyGoliath.class);
        registerPacket("goliath_login", RequestGoliathLogin.class);
        registerPacket("goliath_login_response", ResponseGoliathLogin.class);

        // Master
        registerPacket(RequestMasterCommand.class);
    }

    public static int registerPacket(Class<? extends Packet> c) {
        PacketInfo info = c.getAnnotation(PacketInfo.class);
        return registerPacket(info.name(), c);
    }
    public static int registerPacket(String name, Class<? extends Packet> c) {
        REGISTRY.register(name, c);
        return REGISTRY.getId(c);
    }

    public int getPacketId() {
        return REGISTRY.getId(this.getClass());
    }
    public String getName() {
        return REGISTRY.getIdentifier(this.getClass());
    }

    public abstract JsonMeta serialize();

    public static void serialize(GravSerializer serializer, Packet packet) {
        serialize(serializer, packet, false);
    }

    public static void serialize(GravSerializer serializer, Packet packet, boolean useName) {
        serializer.writeBoolean(useName);
        if(useName) {
            serializer.writeString(packet.getName());
        } else {
            serializer.writeInt(packet.getPacketId());
        }
        packet.serialize().serialize(serializer);
    }

    @SuppressWarnings("unchecked")
    public static <T extends Packet> T deserialize(GravSerializer serializer) {
        boolean useName = serializer.readBoolean();
        Class<? extends Packet> c = useName ? REGISTRY.get(serializer.readString()) : REGISTRY.get(serializer.readInt());
        if (c == null) {
            JsonMeta.deserialize(serializer); // Read packet data but ignore it
            return null; // Don't load packets that don't exist yet
        }
        try {
            return (T) c.getConstructor(JsonMeta.class).newInstance(JsonMeta.deserialize(serializer));
        } catch (Exception e) {
            throw new RuntimeException("Couldn't deserialize packet.", e);
        }
    }
}
