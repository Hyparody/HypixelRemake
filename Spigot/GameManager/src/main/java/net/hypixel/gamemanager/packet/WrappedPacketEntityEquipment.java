package net.hypixel.gamemanager.packet;

import lombok.AllArgsConstructor;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityEquipment;
import org.bukkit.entity.Player;

@AllArgsConstructor
public class WrappedPacketEntityEquipment implements WrappedPacket {
    public PacketPlayOutEntityEquipment packet;
    public Player player;
}
