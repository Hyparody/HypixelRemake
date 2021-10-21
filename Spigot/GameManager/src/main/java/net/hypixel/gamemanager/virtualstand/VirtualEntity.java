package net.hypixel.gamemanager.virtualstand;

import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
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
    public T getBukkitStand() {
        return entity;
    }

    /**
     * Sends the ArmorStand's spawn packet to the player.
     *
     * @param player Player to send packet to.
     */
    public void sendSpawn(Player player) {
        if (entity instanceof EntityLiving) {
            PacketPlayOutSpawnEntityLiving packet = new PacketPlayOutSpawnEntityLiving((EntityLiving) entity);
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
        } else {
            PacketPlayOutSpawnEntity packet = new PacketPlayOutSpawnEntity(entity, entity.getId());
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
        }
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
     * Sends the ArmorStand's teleport packet to the player.
     *
     * @param player   Player to send packet to.
     * @param location Location to teleport to.
     */
    public void sendTeleport(Player player, Location location) {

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

        //Set position and rotation back to original.
        entity.locX = x;
        entity.locY = y;
        entity.locZ = z;
        entity.yaw = yaw;
        entity.pitch = pitch;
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

}
