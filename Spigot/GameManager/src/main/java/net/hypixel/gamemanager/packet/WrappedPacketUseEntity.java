package net.hypixel.gamemanager.packet;

import lombok.AllArgsConstructor;
import net.minecraft.server.v1_12_R1.PacketPlayInUseEntity;
import org.bukkit.entity.Player;

@AllArgsConstructor
public class WrappedPacketUseEntity implements WrappedPacket {
    public PacketPlayInUseEntity packet;
    public Player player;
}
