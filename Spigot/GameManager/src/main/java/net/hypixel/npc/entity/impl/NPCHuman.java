package net.hypixel.npc.entity.impl;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.util.UUIDTypeAdapter;
import net.hypixel.npc.NPC;
import net.hypixel.npc.entity.SkinnableNPCEntity;
import net.hypixel.util.TextUtils;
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
import java.util.*;

public class NPCHuman extends SkinnableNPCEntity {
    EntityPlayer player = null;
    private String name;

    private boolean hideNameTag = false;

    private final Set<UUID> trackedPlayers = new HashSet<>();
    public static final int TRACKING_RANGE = 48;
    public static final double TRACKING_RANGE_SQUARED = TRACKING_RANGE * TRACKING_RANGE;

    public NPCHuman(NPC parent) {
        super(parent);
        this.name = TextUtils.token(10);
    }

    public boolean isHideNameTag() {
        return hideNameTag;
    }

    public void setHideNameTag(boolean hideNameTag) {
        this.hideNameTag = hideNameTag;
        for (UUID trackedPlayer : trackedPlayers) {
            Player player = Bukkit.getPlayer(trackedPlayer);
            if (player != null) setHideNameTag(player, hideNameTag);
        }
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

        final GameProfile profile = new GameProfile(uuid, name);
        String testProfile = "eyJ0aW1lc3RhbXAiOjE0MzQ2MjAwMjczOTcsInByb2ZpbGVJZCI6ImU0MDE1NTBiZjNkNzRlMThiMzYxNWQzNDNjNTliMjA3IiwicHJvZmlsZU5hbWUiOiJaZWFsb2NrIiwiaXNQdWJsaWMiOnRydWUsInRleHR1cmVzIjp7IlNLSU4iOnsidXJsIjoiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9jMTYxNGMyN2NhYTRkYTJlNzhkZTBkNThjMTM0YTUzZGVjZTQ0Mjk5YzZkYTgyMmY4OTI4YTMyZDNlYmI0OCIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19";
        String signature = "h+R5ILhbCgqqSZWtq53ovhNN1cuEIwoMLysbXr2HOvMyu25/BTDBukzBaAJIASLHhrCvD9R3FN4kLNY5E35G2rSPvIWOZmMq26ExD+A9CQ/eujfgpgpuFjpxW3bg3dGML0QrhoXpCT3VbQhFbSTfjn8LtKIdxhK/iET72v1exETFzz5hETnBc+x3C+ahIOvA4ZaL8wzOCQOd97eLoVJu8GuwF58SL0WVm94kK7U3Nq+52IHV5mUeC+GnN5A2JSWxQ8IG7kSBI8lgnQ3LVtLNrljwEWTkHLDl6VNlAef5anDaPWbpBW1ixTH4j2xtRIfzoXHsf1Jktg6/G5KkYzmBRN1ip1aP4ry9Ei+6YbQOg0Tuv1AjonfYUiROoGwcHbtLGjJLrkQw9n9L7PZ2/5Njh4urgF5NzNwRW7Bp9p4TaN51AN8arUewRs1+mh0Q/O8xByXM+0eDsznb/D7ml5YVm54drmPACoPHJ1Tl9AFiUwwH9wxfGoMSL5ja5wvU+HK1HX51vwPqxLxdKdQdoZXdNWapuhxV/N5iyOx4t1u59GoC2eSNbKFZuDECaBuJB6TxDqUs1izBi1xR8kqUDTsTHduFl/pdERfwuDOnrb6lZkcSN02841iPkiYYjArY8gjs2T+AdGmoybNC9mOEs2o+uaUK6cjM3G+Olvw9BYgxhJ0=";
        profile.getProperties().removeAll("textures");
        profile.getProperties().put("textures", new Property("textures", testProfile, signature));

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
        for (UUID playerId : trackedPlayers) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                ((CraftPlayer) player).getHandle().playerConnection.sendPacket(destroy);
                destroyTeam(player);
            }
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

    @Override
    public Location getLocation() {
        return this.player.getBukkitEntity().getLocation();
    }

    @Override
    public Location getEyeLocation() {
        return this.player.getBukkitEntity().getEyeLocation();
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
                setHideNameTag(Bukkit.getPlayer(otherPlayer), hideNameTag);
                trackedPlayers.add(otherPlayer);
            }
        }

        Iterator<UUID> iterator = trackedPlayers.iterator();
        while (iterator.hasNext()) {
            UUID otherPlayer = iterator.next();
            if (!inRange.contains(otherPlayer)) {
                Player p = Bukkit.getPlayer(otherPlayer);
                if (p != null) {
                    sendDespawn(p);
                    destroyTeam(p);
                }
                iterator.remove();
            }
        }
    }

    private void setHideNameTag(Player player, boolean hide) {
        if (player == null) return;
        Scoreboard scoreboard = new Scoreboard();
        ScoreboardTeam team = scoreboard.createTeam(this.player.getUniqueID().toString().replace("-", "").substring(0, 16));
        team.setNameTagVisibility(ScoreboardTeamBase.EnumNameTagVisibility.NEVER);
        scoreboard.addPlayerToTeam(this.player.getName(), team.getName());

        // Send the packets to remove the team from the player's scoreboard then add it again.
        PacketPlayOutScoreboardTeam packetAdd = new PacketPlayOutScoreboardTeam(team, 0);
        PacketPlayOutScoreboardTeam packetRemove = new PacketPlayOutScoreboardTeam(team, 1);

        // Send to the player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packetRemove);
        if (hide) {
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packetAdd);
        }
    }

    /**
     * Sends the packets to remove the team. TODO this is redundant, use setHideNameTag(player, false)
     */
    private void destroyTeam(Player player) {
        if (player == null) return;
        Scoreboard scoreboard = new Scoreboard();
        ScoreboardTeam team = scoreboard.createTeam(this.player.getUniqueID().toString().replace("-", "").substring(0, 16));
        PacketPlayOutScoreboardTeam packetRemove = new PacketPlayOutScoreboardTeam(team, 1);

        // Send to the player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packetRemove);
    }

    @Override
    public boolean isThis(UUID id) {
        return player != null && player.getUniqueID().equals(id);
    }
}
