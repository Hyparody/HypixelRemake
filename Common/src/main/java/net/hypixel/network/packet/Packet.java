package net.hypixel.network.packet;

import net.hypixel.network.util.Registry;
import net.ultragrav.chat.serialization.ComponentSerialization;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;
import org.reflections.Reflections;

import java.util.Set;

public abstract class Packet implements JsonMetaSerializable {
    public static volatile Registry<String, Class<? extends Packet>> REGISTRY = new Registry<>();

    static {
        // Initialize here since this is required for some packets
        ComponentSerialization.init();

        Reflections reflections = new Reflections("net.hypixel.network.packet");
        Set<Class<?>> packets = reflections.getTypesAnnotatedWith(PacketInfo.class);
        for (Class<?> packet : packets) {
            registerPacket(packet.asSubclass(Packet.class));
        }
    }

    public static int registerPacket(Class<? extends Packet> c) {
        PacketInfo info = c.getAnnotation(PacketInfo.class);
        Class<?> prev = REGISTRY.get(info.name());
        if (prev != null) {
            System.out.println("Attempted to register packet twice (prev: " + prev.getName() + ", new: " + c.getName() + ")");
        }
        REGISTRY.register(info.name(), c);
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
        if (useName) {
            serializer.writeString(packet.getName());
        } else {
            serializer.writeInt(packet.getPacketId());
        }
        packet.serialize().serialize(serializer);
    }

    @SuppressWarnings("unchecked")
    public static <T extends Packet> T deserialize(GravSerializer serializer) {
        boolean useName = serializer.readBoolean();
        String name = null;
        int i = -1;
        Class<? extends Packet> c = useName ? REGISTRY.get((name = serializer.readString())) : REGISTRY.get((i = serializer.readInt()));

//        if (useName) {
//            System.out.println("Using name: " + name);
//        } else {
//            System.out.println("NPCHuman: " + i);
//        }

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
