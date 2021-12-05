package net.hypixel.npc.entity.impl;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import lombok.Getter;
import net.hypixel.npc.NPC;
import net.hypixel.npc.Skin;
import net.hypixel.npc.entity.SkinnableNPCEntity;
import net.hypixel.npc.tablist.SkinPacketTracker;
import net.hypixel.util.TextUtils;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.*;

public class NPCHuman extends SkinnableNPCEntity {
    public EntityPlayer player = null;
    private String name;

    @Getter
    private SkinPacketTracker skinTracker;

    private boolean hideNameTag = true;

    private final Set<UUID> trackedPlayers = new HashSet<>();
    public static final int TRACKING_RANGE = 48;
    public static final double TRACKING_RANGE_SQUARED = TRACKING_RANGE * TRACKING_RANGE;

    public NPCHuman(NPC parent) {
        super(parent);
        this.name = TextUtils.token(10);

        this.skinTracker = new SkinPacketTracker(this);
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
        profile.getProperties().removeAll("textures");
        profile.getProperties().put("textures", new Property("textures", getSkin().textures, getSkin().signature));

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

        // Un track the player
        nmsWorld.tracker.untrackEntity(handle);

        player = handle;

        this.skinTracker.onSpawnNPC();

        this.setHideNameTag(this.hideNameTag);
    }

    public void sendFullSpawn(Player player) {
        //Send spawn packets.
        PacketPlayOutNamedEntitySpawn spawn = new PacketPlayOutNamedEntitySpawn(this.player);

        sendTabAdd(player);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(spawn);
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

    public void sendTabAdd(Player player) {
        PacketPlayOutPlayerInfo info = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, this.player);

        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(info);
    }

    public void sendTabRemove(Player player) {
        PacketPlayOutPlayerInfo infoRemove = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER, this.player);

        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(infoRemove);
    }

    @Override
    public void teleport(Location location) {
        //Might need to send packets?
        player.setLocation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        player.setHeadRotation(location.getYaw());
    }

    public void sendLocation(Player player) {
        PacketPlayOutEntityTeleport packet = new PacketPlayOutEntityTeleport(this.player);

        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    @Override
    public Location getLocation() {
        return this.player.getBukkitEntity().getLocation();
    }

    @Override
    public Location getEyeLocation() {
        return this.player.getBukkitEntity().getEyeLocation();
    }

    void setSkin(Skin skin) {
        if (player == null) return; // Not spawned yet, don't need to respawn

        GameProfile profile = player.getProfile();
        profile.getProperties().removeAll("textures");
        profile.getProperties().put("textures", new Property("textures", skin.textures, skin.signature));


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
        Set<Player> inRange = new HashSet<>();

        //Find players in range. (There will only ever be <180 players in a single server and they'll
        // all be close together anyways, so this should be fine.
        for (Player otherPlayer : player.getWorld().getWorld().getPlayers()) {
            double distance = player.getBukkitEntity().getLocation().distanceSquared(otherPlayer.getLocation());
            if (distance <= TRACKING_RANGE_SQUARED) inRange.add(otherPlayer);
        }

        // Send spawn packets to those that are new.
        for (Player otherPlayer : inRange) {
            if (!trackedPlayers.contains(otherPlayer.getUniqueId())) {
//                sendFullSpawn(Bukkit.getPlayer(otherPlayer));
                skinTracker.updateViewer(otherPlayer);
                setHideNameTag(otherPlayer, hideNameTag);
                trackedPlayers.add(otherPlayer.getUniqueId());
            }
        }

        Iterator<UUID> iterator = trackedPlayers.iterator();
        while (iterator.hasNext()) {
            UUID otherPlayer = iterator.next();
            Player p = Bukkit.getPlayer(otherPlayer);
            if (!inRange.contains(p)) {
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
