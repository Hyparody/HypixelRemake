package net.hypixel.gamemanager.interactivemenu;

import net.hypixel.gamemanager.virtualstand.VirtualEntity;
import net.minecraft.server.v1_12_R1.EntityArmorStand;
import net.minecraft.server.v1_12_R1.EnumItemSlot;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Vector;

public class NMSInteractiveElement extends InteractiveElement {

    public static final double SELECT_MOVEMENT = 1.5D;

    private final VirtualEntity<EntityArmorStand> stand;
    private final VirtualEntity<EntityArmorStand> title;

    private final Location restLocation;
    private final Vector direction;
    private double selectedPercent = 0.0D;

    public NMSInteractiveElement(Player player, Location location) {
        super(player);

        this.stand = new VirtualEntity<>(new EntityArmorStand(null));
        this.title = new VirtualEntity<>(new EntityArmorStand(null));

        this.restLocation = location.clone();

        //Get direction from location to player eye location.
        this.direction = player.getEyeLocation().subtract(restLocation).toVector().normalize();
        this.direction.setY(0);
    }

    @Override
    public void spawn() {
        stand.getBukkitStand().setMarker(true);
        stand.getBukkitStand().setInvisible(true);
        stand.sendSpawn(getPlayer());
        stand.sendMeta(getPlayer());

        title.getBukkitStand().setInvisible(true);
        title.getBukkitStand().setMarker(true);
        title.sendSpawn(getPlayer());
        title.sendMeta(getPlayer());

        ItemStack stack = new ItemStack(Material.SKULL_ITEM, 1, (byte) 3);
        //Set skull owner to "Grav".
        SkullMeta meta = (SkullMeta) stack.getItemMeta();
        meta.setOwner("Grav");
        stack.setItemMeta(meta);

        stand.sendEquipment(getPlayer(), EnumItemSlot.HEAD, CraftItemStack.asNMSCopy(stack));
    }

    @Override
    public void destroy() {
        stand.sendDestroy(getPlayer());
    }

    @Override
    public void setTitle(String title) {
        this.title.getBukkitStand().setCustomName(title);
        this.title.getBukkitStand().setCustomNameVisible(true);
        this.title.sendMeta(getPlayer());
    }

    @Override
    public void update() {
        if (this.isSelected() && selectedPercent != 1D) {
            selectedPercent = Math.min(1D, selectedPercent+0.05);
            stand.sendTeleport(getPlayer(), getSelectedLocation(selectedPercent));
        } else if (selectedPercent != 0D) {
            selectedPercent = Math.max(0D, selectedPercent-0.05);
            stand.sendTeleport(getPlayer(), getSelectedLocation(selectedPercent));
        }
    }

    public Location getSelectedLocation(double selectedPercent) {
        double s = (1D-Math.cos(selectedPercent * Math.PI)) / 2D;
        return restLocation.add(direction.multiply(s * SELECT_MOVEMENT));
    }
}
