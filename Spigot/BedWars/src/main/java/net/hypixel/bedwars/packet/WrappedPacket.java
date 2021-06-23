package net.hypixel.bedwars.packet;

import net.hypixel.util.registry.Registry;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityEquipment;

import java.util.UUID;
import java.util.function.BiFunction;

public interface WrappedPacket {
    Registry<Class<?>, BiFunction<Object, UUID, WrappedPacket>> REGISTRY = new Registry<>();

    static void init() {
        REGISTRY.register(PacketPlayOutEntityEquipment.class, (p, i) -> new WrappedPacketPlayOutEntityEquipment((PacketPlayOutEntityEquipment) p, i));
    }
}
