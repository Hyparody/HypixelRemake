package net.hypixel.network.base.connection.packet;

import net.hypixel.network.base.connection.Registry;
import net.hypixel.network.base.connection.RequestKeepAlive;
import net.hypixel.network.base.connection.packet.balance.request.RequestEnterMatchMaker;
import net.hypixel.network.base.connection.packet.balance.request.RequestExitMatchMakerNotification;
import net.hypixel.network.base.connection.packet.balance.request.RequestUpdateGameState;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;

public abstract class Packet {
    public static final Registry<String, Class<? extends Packet>> REGISTRY = new Registry<>();

    static {
        registerPacket("keep_alive", RequestKeepAlive.class);
        registerPacket("match_maker_enter", RequestEnterMatchMaker.class);
        registerPacket("match_maker_exit_notif", RequestExitMatchMakerNotification.class);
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
        serializer.writeString(packet.getName());
        packet.getData().serialize(serializer);
    }

    public static <T extends Packet> T deserialize(GravSerializer serializer) {
        String name = serializer.readString();
        Class<? extends Packet> c = REGISTRY.get(name);
        try {
            T obj = (T) c.getConstructor(Meta.class).newInstance(new Meta(serializer));
            return obj;
        } catch (Exception e) {
            throw new RuntimeException("Couldn't deserialize packet.", e);
        }
    }
}
