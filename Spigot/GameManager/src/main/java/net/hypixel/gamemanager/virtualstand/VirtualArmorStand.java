package net.hypixel.gamemanager.virtualstand;

import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;

public class VirtualArmorStand {
    private final EntityArmorStand armorStand;

    /**
     * Creates a new VirtualArmorStand.
     */
    public VirtualArmorStand() {
        armorStand = new EntityArmorStand(null);
    }

    /**
     * Gets the ArmorStand's Bukkit entity.
     *
     * @return ArmorStand
     */
    public ArmorStand getBukkitStand() {
        return (ArmorStand) armorStand.getBukkitEntity();
    }

    /**
     * Sends the ArmorStand's spawn packet to the player.
     *
     * @param player Player to send packet to.
     */
    public void sendSpawn(Player player) {
        PacketPlayOutSpawnEntityLiving packet = new PacketPlayOutSpawnEntityLiving(armorStand);
        //Send packet to player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    /**
     * Sends the ArmorStand's metadata packet to the player.
     *
     * @param player Player to send packet to.
     */
    public void sendMeta(Player player) {
        PacketPlayOutEntityMetadata packet = new PacketPlayOutEntityMetadata(armorStand.getId(), armorStand.getDataWatcher(), false);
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
        PacketPlayOutEntityEquipment packet = new PacketPlayOutEntityEquipment(armorStand.getId(), slot, itemStack);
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

        armorStand.locX = location.getX();
        armorStand.locY = location.getY();
        armorStand.locZ = location.getZ();
        armorStand.yaw = location.getYaw();
        armorStand.pitch = location.getPitch();

        PacketPlayOutEntityTeleport packet = new PacketPlayOutEntityTeleport(armorStand);
        //Send packet to player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    /**
     * Sends the ArmorStand's destroy packet to the player.
     *
     * @param player Player to send packet to.
     */
    public void sendDestroy(Player player) {
        PacketPlayOutEntityDestroy packet = new PacketPlayOutEntityDestroy(armorStand.getId());
        //Send packet to player.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

}
