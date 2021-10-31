package net.hypixel.gamemanager.packet;

import net.hypixel.util.registry.Registry;
import net.minecraft.server.v1_12_R1.PacketPlayInUseEntity;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityEquipment;
import org.bukkit.entity.Player;

import java.util.function.BiFunction;

public interface WrappedPacket {
    Registry<Class<?>, BiFunction<Object, Player, WrappedPacket>> REGISTRY = new Registry<>();

    static void init() {
        REGISTRY.register(PacketPlayOutEntityEquipment.class, (p, i) -> new WrappedPacketEntityEquipment((PacketPlayOutEntityEquipment) p, i));
        REGISTRY.register(PacketPlayInUseEntity.class, (p, i) -> new WrappedPacketUseEntity((PacketPlayInUseEntity) p, i));
    }
}
