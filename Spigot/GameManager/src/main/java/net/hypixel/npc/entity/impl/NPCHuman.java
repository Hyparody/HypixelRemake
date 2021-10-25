package net.hypixel.npc.entity.impl;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.util.UUIDTypeAdapter;
import net.hypixel.npc.NPC;
import net.hypixel.npc.entity.NPCEntity;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class NPCHuman extends NPCEntity {

    EntityPlayer player = null;
    private String name;

    private final Set<UUID> trackedPlayers = new HashSet<>();
    public static final int TRACKING_RANGE = 64;
    public static final double TRACKING_RANGE_SQUARED = TRACKING_RANGE * TRACKING_RANGE;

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
            parent.setId(uuid);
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
        nmsWorld.getChunkAt(loc.getChunk().getX(), loc.getChunk().getZ()).d = false;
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

    public void sendSpawn(Player player) {
        //Send spawn packets.
        PacketPlayOutPlayerInfo info = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, this.player);
        PacketPlayOutNamedEntitySpawn spawn = new PacketPlayOutNamedEntitySpawn(this.player);
        PacketPlayOutPlayerInfo infoRemove = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER, this.player);

        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(info);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(spawn);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(infoRemove);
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

    public void sendDespawn(Player player) {
        if (player == null) return;
        //Send despawn packet.
        PacketPlayOutEntityDestroy destroy = new PacketPlayOutEntityDestroy(this.player.getId());
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(destroy);
    }

    @Override
    public void teleport(Location location) {
        //Might need to send packets?
        player.setLocation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        player.setHeadRotation(location.getYaw());
    }

    /**
     * Sets the skin of the npc to the player with the given UUID.
     *
     * @param uuid The UUID of the player that has the skin to set.
     */
    public void setSkin(UUID uuid) {
        GameProfile profile = player.getProfile();
        try {
            HttpsURLConnection connection = (HttpsURLConnection) new URL(String.format("https://sessionserver.mojang.com/session/minecraft/profile/%s?unsigned=false", UUIDTypeAdapter.fromUUID(uuid))).openConnection();

            if (connection.getResponseCode() == HttpsURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder reply = new StringBuilder();
                while (reader.ready()) {
                    reply.append(reader.readLine());
                    reply.append("\n");
                }
                reader.close();
                String skin = reply.toString().split("\"value\" : \"")[1].split("\"")[0];
                String signature = reply.toString().split("\"signature\" : \"")[1].split("\"")[0];

                profile.getProperties().removeAll("textures");
                profile.getProperties().put("textures", new Property("textures", skin, signature));
            } else {
                System.out.println("Connection could not be opened (Response code " + connection.getResponseCode() + ", " + connection.getResponseMessage() + ")");
                return;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        PacketPlayOutPlayerInfo info = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, player);
        PacketPlayOutPlayerInfo infoRemove = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER, player);
        PacketPlayOutEntityDestroy destroy = new PacketPlayOutEntityDestroy(player.getId());
        PacketPlayOutNamedEntitySpawn spawn = new PacketPlayOutNamedEntitySpawn(player);


        for (Player player : player.getWorld().getWorld().getPlayers()) {
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(destroy);
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(info);
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(spawn);
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(infoRemove);
        }
    }

    @Override
    public void tick() {
        Set<UUID> inRange = new HashSet<>();

        //Find players in range. (There will only ever be <180 players in a single server and they'll
        // all be close together anyways, so this should be fine.
        for (Player otherPlayer : player.getWorld().getWorld().getPlayers()) {
            double distance = player.getBukkitEntity().getLocation().distanceSquared(otherPlayer.getLocation());
            if (distance <= TRACKING_RANGE_SQUARED) inRange.add(otherPlayer.getUniqueId());
        }

        // Send spawn packets to those that are new.
        for (UUID otherPlayer : inRange) {
            if (!trackedPlayers.contains(otherPlayer)) {
                sendSpawn(Bukkit.getPlayer(otherPlayer));
                trackedPlayers.add(otherPlayer);
            }
        }

        //Send despawn packets to those that aren't in range anymore.
        for (UUID otherPlayer : trackedPlayers) {
            if (!inRange.contains(otherPlayer)) {
                sendDespawn(Bukkit.getPlayer(otherPlayer));
                trackedPlayers.remove(otherPlayer);
            }
        }
    }

    @Override
    public boolean isThis(UUID id) {
        return player != null && player.getUniqueID().equals(id);
    }
}
