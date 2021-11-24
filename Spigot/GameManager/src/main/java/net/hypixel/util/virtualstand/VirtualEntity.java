package net.hypixel.util.virtualstand;

import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class VirtualEntity<T extends Entity> {
    private final T entity;

    /**
     * Creates a new VirtualArmorStand.
     */
    public VirtualEntity(T entity) {
        this.entity = entity;
    }

    /**
     * Gets the ArmorStand's Bukkit entity.
     *
     * @return ArmorStand
     */
    public T getEntity() {
        return entity;
    }

    public void sendSpawn(Player player) {
        sendSpawn(player, getLocation());
    }

    /**
     * Sends the ArmorStand's spawn packet to the player.
     *
     * @param player Player to send packet to.
     */
    public void sendSpawn(Player player, Location location) {

        double x = entity.locX;
        double y = entity.locY;
        double z = entity.locZ;
        float yaw = entity.yaw;
        float pitch = entity.pitch;

        entity.locX = location.getX();
        entity.locY = location.getY();
        entity.locZ = location.getZ();
        entity.yaw = location.getYaw();
        entity.pitch = location.getPitch();

        if (entity instanceof EntityLiving) {
            PacketPlayOutSpawnEntityLiving packet = new PacketPlayOutSpawnEntityLiving((EntityLiving) entity);
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
        } else {
            PacketPlayOutSpawnEntity packet = new PacketPlayOutSpawnEntity(entity, EntityTypes.b.a(entity.getClass()));
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
        }

        entity.locX = x;
        entity.locY = y;
        entity.locZ = z;
        entity.yaw = yaw;
        entity.pitch = pitch;
    }

    public void setLocation(Location location) {
        entity.locX = location.getX();
        entity.locY = location.getY();
        entity.locZ = location.getZ();
        entity.yaw = location.getYaw();
        entity.pitch = location.getPitch();

    }

    public Location getLocation() {
        return new Location(entity.world.getWorld(), entity.locX, entity.locY, entity.locZ, entity.yaw, entity.pitch);
    }

    /**
     * Sends the ArmorStand's metadata packet to the player.
     *
     * @param player Player to send packet to.
     */
    public void sendMeta(Player player) {
        PacketPlayOutEntityMetadata packet = new PacketPlayOutEntityMetadata(entity.getId(), entity.getDataWatcher(), false);
        //Send packet to player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    /**
     * Sends the ArmorStand's equipment packet to the player.
     *
     * @param player    Player to send packet to.
     * @param slot      Slot to equip item to.
     * @param itemStack Item to equip.
     */
    public void sendEquipment(Player player, EnumItemSlot slot, ItemStack itemStack) {
        PacketPlayOutEntityEquipment packet = new PacketPlayOutEntityEquipment(entity.getId(), slot, itemStack);
        //Send packet to player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    /**
     * Teleport this virtual entity for one specific player
     *
     * @param player   Player
     * @param location Location
     */
    public void sendTeleport(Player player, Location location) {
        sendTeleport(player, location, false);
    }

    public void updatePosition(Player player) {
        sendTeleport(player, getLocation());
    }

    /**
     * Sends the ArmorStand's teleport packet to the player.
     *
     * @param player   Player to send packet to.
     * @param location Location to teleport to.
     */
    public void sendTeleport(Player player, Location location, boolean set) {

        //Store current position and rotation, change it, send packet, then change it back.
        double x = entity.locX;
        double y = entity.locY;
        double z = entity.locZ;
        float yaw = entity.yaw;
        float pitch = entity.pitch;

        entity.locX = location.getX();
        entity.locY = location.getY();
        entity.locZ = location.getZ();
        entity.yaw = location.getYaw();
        entity.pitch = location.getPitch();

        PacketPlayOutEntityTeleport packet = new PacketPlayOutEntityTeleport(entity);
        //Send packet to player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);

        sendLook(player, entity.yaw, entity.pitch);

        //Set position and rotation back to original.
        if (!set) {
            entity.locX = x;
            entity.locY = y;
            entity.locZ = z;
            entity.yaw = yaw;
            entity.pitch = pitch;
        }
    }

    public void sendLook(Player player, float yaw, float pitch) {
        sendLook(player, yaw, pitch, false);
    }

    /**
     * Sends the ArmorStand's look packet to the player.
     *
     * @param player Player to send packet to.
     * @param yaw    Yaw to look at.
     * @param pitch  Pitch to look at.
     */
    public void sendLook(Player player, float yaw, float pitch, boolean set) {

        //Store current rotation, change it, send packet, then change it back.
        float yaw2 = entity.yaw;
        float pitch2 = entity.pitch;

        entity.yaw = yaw;
        entity.pitch = pitch;

        byte bYaw = (byte) (yaw * 256.0F / 360.0F);
        byte bPitch = (byte) (pitch * 256.0F / 360.0F);

        PacketPlayOutEntity.PacketPlayOutEntityLook packet = new PacketPlayOutEntity.PacketPlayOutEntityLook(entity.getId(), bYaw, bPitch, true);

        //Send packet to player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);

        //Set position and rotation back to original.
        if (!set) {
            entity.yaw = yaw2;
            entity.pitch = pitch2;
        }
    }

    /**
     * Sends the ArmorStand's destroy packet to the player.
     *
     * @param player Player to send packet to.
     */
    public void sendDestroy(Player player) {
        PacketPlayOutEntityDestroy packet = new PacketPlayOutEntityDestroy(entity.getId());
        //Send packet to player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    /**
     * Sends the armor stand's spawn packet to all players within range (players that have the spawn location in their chunk map)
     */
    public void sendSpawn(Location location) {
        setLocation(location);
        Packet<?> spawnPacket;
        if (entity instanceof EntityLiving) {
            spawnPacket = new PacketPlayOutSpawnEntityLiving((EntityLiving) entity);
        } else {
            spawnPacket = new PacketPlayOutSpawnEntity(entity, EntityTypes.b.a(entity.getClass()));
        }
        //Send packet to all players within range.
        WorldServer worldServer = ((CraftWorld) location.getWorld()).getHandle();
        PlayerChunk chunk = worldServer.getPlayerChunkMap().getChunk(location.getBlockX() >> 4, location.getBlockZ() >> 4);
        if (chunk != null) {
            for (EntityPlayer player : chunk.c) {
                player.playerConnection.sendPacket(spawnPacket);
            }
        }
    }

    public void sendSpawn() {
        sendSpawn(getLocation());
    }

    public void sendDestroy() {
        Packet<?> destroyPacket = new PacketPlayOutEntityDestroy(entity.getId());
        //Send packet to all players within range.
        WorldServer worldServer = (WorldServer) entity.world;
        PlayerChunk chunk = worldServer.getPlayerChunkMap().getChunk((int) entity.locX >> 4, (int) entity.locZ >> 4);
        if (chunk != null) {
            for (EntityPlayer player : chunk.c) {
                player.playerConnection.sendPacket(destroyPacket);
            }
        }
    }

    /**
     * Sends the armor stand's metadata packet to all players within range (players that have the spawn location in their chunk map)
     */
    public void sendMeta() {
        PacketPlayOutEntityMetadata packet = new PacketPlayOutEntityMetadata(entity.getId(), entity.getDataWatcher(), false);
        //Send packet to all players within range.
        WorldServer worldServer = (WorldServer) entity.world;
        PlayerChunk chunk = worldServer.getPlayerChunkMap().getChunk((int) entity.locX >> 4, (int) entity.locZ >> 4);
        if (chunk != null) {
            for (EntityPlayer player : chunk.c) {
                player.playerConnection.sendPacket(packet);
            }
        }
    }

    public void sendHeadRotation(Player player, float yaw) {
        PacketPlayOutEntityHeadRotation packet = new PacketPlayOutEntityHeadRotation(entity, (byte) (yaw * 256 / 360));
        //Send packet to player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    public void sendHeadRotation(Player player) {
        sendHeadRotation(player, entity.yaw);
    }

    public void sendHeadRotation() {
        float yaw = getLocation().getYaw();
        PacketPlayOutEntityHeadRotation packet = new PacketPlayOutEntityHeadRotation(entity, (byte) (yaw * 256 / 360));
        //Send packet to all players within range.
        WorldServer worldServer = (WorldServer) entity.world;
        PlayerChunk chunk = worldServer.getPlayerChunkMap().getChunk((int) entity.locX >> 4, (int) entity.locZ >> 4);
        if (chunk != null) {
            for (EntityPlayer player : chunk.c) {
                player.playerConnection.sendPacket(packet);
            }
        }
    }

    public void mount(Entity mount) {
        this.entity.passengers.add(mount);
        PacketPlayOutMount packet = new PacketPlayOutMount(entity);
        //Send packet to all players within range.
        WorldServer worldServer = (WorldServer) entity.world;
        PlayerChunk chunk = worldServer.getPlayerChunkMap().getChunk((int) entity.locX >> 4, (int) entity.locZ >> 4);
        if (chunk != null) {
            for (EntityPlayer player : chunk.c) {
                player.playerConnection.sendPacket(packet);
            }
        }
    }

    public void sendMount(Player player, Entity mount) {
        this.entity.passengers.add(mount);
        PacketPlayOutMount packet = new PacketPlayOutMount(entity);
        //Send packet to player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
        this.entity.passengers.remove(mount);
    }

    public void sendEquipment(EnumItemSlot slot, ItemStack itemStack) {
        PacketPlayOutEntityEquipment packet = new PacketPlayOutEntityEquipment(entity.getId(), slot, itemStack);
        //Send packet to all players within range.
        WorldServer worldServer = (WorldServer) entity.world;
        PlayerChunk chunk = worldServer.getPlayerChunkMap().getChunk((int) entity.locX >> 4, (int) entity.locZ >> 4);
        if (chunk != null) {
            for (EntityPlayer player : chunk.c) {
                player.playerConnection.sendPacket(packet);
            }
        }
    }

    public static long toLong(double var0) {
        var0 *= 4096.0;
        long var2 = (long) var0;
        return var0 < (double) var2 ? var2 - 1L : var2;
    }

    private Packet<?> getTeleportPacket(Location location) {
        Packet<?> packet;

        double currX = entity.locX;
        double currY = entity.locY;
        double currZ = entity.locZ;

        //Convert to long
        long currXLong = toLong(currX);
        long currYLong = toLong(currY);
        long currZLong = toLong(currZ);

        long locXLong = toLong(location.getX());
        long locYLong = toLong(location.getY());
        long locZLong = toLong(location.getZ());

        long differenceX = locXLong - currXLong;
        long differenceY = locYLong - currYLong;
        long differenceZ = locZLong - currZLong;

        byte yaw = (byte) (location.getYaw() * 256 / 360);
        byte pitch = (byte) (location.getPitch() * 256 / 360);

        entity.locX = location.getX();
        entity.locY = location.getY();
        entity.locZ = location.getZ();
        entity.yaw = location.getYaw();
        entity.pitch = location.getPitch();

        //Check if the difference is greater than the max amount of movement allowed for rel move
        if (Math.abs(differenceX) > 32767 || Math.abs(differenceY) > 32767 || Math.abs(differenceZ) > 32767) {
            packet = new PacketPlayOutEntityTeleport(entity);
        } else {
            packet = new PacketPlayOutEntity.PacketPlayOutRelEntityMoveLook(entity.getId(), differenceX, differenceY, differenceZ, yaw, pitch, true);
        }
        return packet;
    }

    /**
     * Sends the armor stand's teleport packet to all players within range (players that have the spawn location in their chunk map)
     */
    public void teleport(Location location) {

        Packet<?> packet = getTeleportPacket(location);

        //Send packet to all players within range.
        WorldServer worldServer = (WorldServer) entity.world;
        PlayerChunk chunk = worldServer.getPlayerChunkMap().getChunk((int) entity.locX >> 4, (int) entity.locZ >> 4);
        if (chunk != null) {
            for (EntityPlayer player : chunk.c) {
                player.playerConnection.sendPacket(packet);
            }
        }
    }

    public void teleport(Location location, Player player) {
        Packet<?> packet = getTeleportPacket(location);
        //Send packet to player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }
}