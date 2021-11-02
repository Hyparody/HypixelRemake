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
        this.name = "[NPC] " + TextUtils.token(10);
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

        final GameProfile profile = new GameProfile(uuid, name); // TODO: Change name
        String testProfile = "ewogICJ0aW1lc3RhbXAiIDogMTYzMzk3ODM5NzU4MCwKICAicHJvZmlsZUlkIiA6ICI5N2QyYzVkYzViZGI0MzBiOWZmNTAzMzU2MDRlMmRmZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJDVE1NTU1NTU1NIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzRhMjA2M2Q1ZmU5M2E2NjdlNTY4YjE3ZTI5ZmU3ZTI4NTk0NzZlNzMyNDZmNjkxZTIyMzIxMGNlMDg0YjU0ODgiCiAgICB9CiAgfQp9";
        String signature = "CUxH9A8DI8kjg+3FBDHC3VJlRI/W13tQdWh+UfgBXpr+f8pR8XZyZRHYqL2PWfoCM3+w3jGh3/pLs+uVvYifqW26+GDGy6DdOEIneL1+LdrlzTC5GlPxiouOtQwThZR4MEJfzGRGu2cqymdrF0mXN7c2CtK/K+FJ0dEVd1E0aSaNt995gFNxrIuLk4zUEoNVAWKXyrSI2SJC7KsucujJXzR4ADi9PspZ3E/Qc02FV6BTrixAB4z/g21hqeAq7y+j2lyhIJwcJmz4HVZm6KtLC4azOBWLtYSh6ARXviIPLO6R7TauH6kQDyp4Cll3ISQ7lUNQmuVcfMfnc+ybYO2Lu2mzxp0pHxhfbcinMib4jqLT18AHA2vqdEm+Cjp61M0cJve6s4DA5G4TjYiSHDRxt6CCIx+czZtU9Idp3mXD+JBdir8T7yv3670jlEfPGeDKrOHkudyzPz3pXCYLa6DcIVN0tr3ZwOwox8f/0jnM27UbxRPTUy0fVcgNkPnMemOUTFyXc4wASEoIuIc6AafUQZsGsG1EPvzPITnX38X+WhEepN5ej1MWyE6Xu/YbZloG4iGYbLHewJquCg8mHKB8yShqsYpSAcPKs/BgchCoA9zTphcU8w+sVeO1v+LbNvwN1t6T998s9sjrHNKvzNCecQE+xIVd1ObonlTBbynh5RM=";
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
