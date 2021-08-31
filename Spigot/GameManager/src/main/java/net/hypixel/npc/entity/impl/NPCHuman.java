package net.hypixel.npc.entity.impl;

import com.mojang.authlib.GameProfile;
import net.hypixel.npc.NPC;
import net.hypixel.npc.entity.NPCEntity;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.UUID;

public class NPCHuman extends NPCEntity {

    EntityPlayer player = null;
    private String name;

    public NPCHuman(NPC parent, String name) {
        super(parent);
        this.name = name.substring(0, Math.min(16, name.length()));
    }

    /**
     * Spawns the NPC at the given location.
     *
     * @param loc the location to spawn at
     */
    @Override
    public void spawn(Location loc) {
        final WorldServer nmsWorld = ((CraftWorld) loc.getWorld()).getHandle();

        UUID uuid = parent.getId();
        if (uuid.version() == 4) { // clear version
            long msb = uuid.getMostSignificantBits();
            msb &= ~0x0000000000004000L;
            msb |= 0x0000000000002000L;
            uuid = new UUID(msb, uuid.getLeastSignificantBits());
        }

        final GameProfile profile = new GameProfile(uuid, name); // TODO: Change name

        final EntityPlayer handle = new EntityPlayer(
                nmsWorld.getServer().getServer(),
                nmsWorld,
                profile,
                new PlayerInteractManager(nmsWorld)) {
            @Override
            public boolean damageEntity(DamageSource damagesource, float f) { //Prevent damaging this npc.
                return false;
            }
        };

        new PlayerConnection(Objects.requireNonNull(nmsWorld.getMinecraftServer()), new NetworkManager(EnumProtocolDirection.CLIENTBOUND), handle);

        handle.setLocation(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
        handle.setHeadRotation(loc.getYaw());
        nmsWorld.addEntity(handle);
        nmsWorld.players.remove(handle);

        PacketPlayOutPlayerInfo info = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, handle);
        PacketPlayOutNamedEntitySpawn spawn = new PacketPlayOutNamedEntitySpawn(handle);
        PacketPlayOutPlayerInfo infoRemove = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER, handle);

        for (Player player : loc.getWorld().getPlayers()) {
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(info);
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(spawn);
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(infoRemove);
        }

        player = handle;
    }

    @Override
    public void destroy() {
        player.die();
        //Send destroy packets.
        PacketPlayOutEntityDestroy destroy = new PacketPlayOutEntityDestroy(player.getId());
        for (EntityHuman player : player.getWorld().players) {
            ((EntityPlayer) player).playerConnection.sendPacket(destroy);
        }
    }

    @Override
    public void teleport(Location location) {
        //Might need to send packets?
        player.setLocation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        player.setHeadRotation(location.getYaw());
    }

    @Override
    public boolean isThis(UUID id) {
        return player != null && player.getUniqueID().equals(id);
    }
}
