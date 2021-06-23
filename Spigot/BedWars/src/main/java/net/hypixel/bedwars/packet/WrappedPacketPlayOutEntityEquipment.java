package net.hypixel.bedwars.packet;

import lombok.AllArgsConstructor;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityEquipment;

import java.util.UUID;

@AllArgsConstructor
public class WrappedPacketPlayOutEntityEquipment implements WrappedPacket {
    public PacketPlayOutEntityEquipment packet;
    public UUID player;

}
