package net.hypixel.network.base.connection.packet;

import net.hypixel.network.base.connection.Registry;
import net.hypixel.network.base.connection.packet.balance.request.RequestEnterMatchMaker;
import net.hypixel.network.base.connection.packet.balance.request.RequestExitMatchMaker;
import net.hypixel.network.base.connection.packet.balance.request.RequestUpdateGameState;
import net.hypixel.network.base.connection.packet.balance.request.RequestUpdatePlayerCount;
import net.hypixel.network.base.connection.packet.basic.*;
import net.hypixel.network.base.connection.packet.database.request.RequestPlayerData;
import net.hypixel.network.base.connection.packet.database.request.RequestUpdatePlayerData;
import net.hypixel.network.base.connection.packet.database.response.ResponsePlayerData;
import net.hypixel.network.base.connection.packet.party.request.RequestPartyById;
import net.hypixel.network.base.connection.packet.party.request.RequestPartyByPlayer;
import net.hypixel.network.base.connection.packet.proxy.request.RequestGetPlayerServer;
import net.hypixel.network.base.connection.packet.proxy.request.RequestMovePlayerPlayer;
import net.hypixel.network.base.connection.packet.proxy.request.RequestMovePlayerServer;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;

public abstract class Packet {
    public static volatile Registry<String, Class<? extends Packet>> REGISTRY = new Registry<>();

    static {
        registerPacket("packet_palette", PacketPalette.class); //Preferably keep at the top

        registerPacket("keep_alive", RequestKeepAlive.class);
        registerPacket("disconnect", RequestDisconnect.class);
        registerPacket("match_maker_exit", RequestExitMatchMaker.class);
        registerPacket("player_count", RequestUpdatePlayerCount.class);
        registerPacket("player_data_get", RequestPlayerData.class);
        registerPacket("player_data_update", RequestUpdatePlayerData.class);
        registerPacket("identify_instance", RequestIdentifyInstance.class);
        registerPacket("identify_proxy", RequestIdentifyProxy.class);
        registerPacket("player_data_get", ResponsePlayerData.class);
        registerPacket("party_by_id", RequestPartyById.class);
        registerPacket("party_by_player", RequestPartyByPlayer.class);
        registerPacket("player_server_get", RequestGetPlayerServer.class);
        registerPacket("move_ps", RequestMovePlayerServer.class);
        registerPacket("move_pp", RequestMovePlayerPlayer.class);
        registerPacket("match_maker_enter", RequestEnterMatchMaker.class);
        registerPacket("game_state", RequestUpdateGameState.class);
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

    public abstract Meta getData();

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
        packet.getData().serialize(serializer);
    }

    public static <T extends Packet> T deserialize(GravSerializer serializer) {
        boolean useName = serializer.readBoolean();
        Class<? extends Packet> c = useName ? REGISTRY.get(serializer.readString()) : REGISTRY.get(serializer.readInt());
        try {
            T obj = (T) c.getConstructor(Meta.class).newInstance(new Meta(serializer));
            return obj;
        } catch (Exception e) {
            throw new RuntimeException("Couldn't deserialize packet.", e);
        }
    }
}
