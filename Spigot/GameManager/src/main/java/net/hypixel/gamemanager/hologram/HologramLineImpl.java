package net.hypixel.gamemanager.hologram;

import net.hypixel.util.events.EventSubscriptions;
import net.minecraft.server.v1_12_R1.DataWatcher;
import net.minecraft.server.v1_12_R1.DataWatcherObject;
import net.minecraft.server.v1_12_R1.Entity;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityMetadata;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.util.function.Function;

public class HologramLineImpl extends HologramLine {

    public static DataWatcherObject<String> customNameObject;
    public static DataWatcherObject<Boolean> customNameVisibleObject;

    static {
        try {
            Field fieldCN = Entity.class.getDeclaredField("aB");
            Field fieldCNV = Entity.class.getDeclaredField("aC");
            fieldCN.setAccessible(true);
            fieldCNV.setAccessible(true);
            customNameObject = (DataWatcherObject<String>) fieldCN.get(null);
            customNameVisibleObject = (DataWatcherObject<Boolean>) fieldCNV.get(null);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    private ArmorStand stand;

    public HologramLineImpl(Location location) {
        stand = (ArmorStand) location.getWorld().spawnEntity(location, EntityType.ARMOR_STAND);
        stand.setVisible(false);
        stand.setMarker(true);
        stand.setCustomNameVisible(false);
        stand.setInvulnerable(true);
        stand.setCollidable(false);
        stand.setGravity(false);

        EventSubscriptions.instance.subscribe(this, HologramLineImpl.class);
    }

    @Override
    public void setText(Player player, String text) {
        if (!stand.isValid()) invalidate();

        //Create data watcher.
        DataWatcher watcher = new DataWatcher(null); //Pretty sure it's safe to be null.

        //Register the values for custom name and custom name visible.
        watcher.register(customNameObject, ChatColor.translateAlternateColorCodes('&', text));
        watcher.register(customNameVisibleObject, true);

        //Create and send packet.
        PacketPlayOutEntityMetadata metadata = new PacketPlayOutEntityMetadata(stand.getEntityId(), watcher, true); //Can be either true or false technically.
        ((CraftPlayer)player).getHandle().playerConnection.sendPacket(metadata);
    }

    @Override
    public void setTextProvider(Function<Player, String> textProvider) {
        throw new UnsupportedOperationException("This type of hologram does not support this per-player text providers.");
    }

    @Override
    public void setText(String text) {
        //Literally just set the actual armor stand's
        //custom name to the text through bukkit.
        //Which will just set it for everyone.
        if (!stand.isValid()) invalidate();
        stand.setCustomName(ChatColor.translateAlternateColorCodes('&', text));
        stand.setCustomNameVisible(true);
    }

    @Override
    public void destroy() {
        if (!stand.isValid()) invalidate();
        stand.remove();
        EventSubscriptions.instance.unSubscribe(this, HologramLineImpl.class);
    }

    public void invalidate() {
        for (org.bukkit.entity.Entity entity : stand.getWorld().getEntities()) {
            //Find the entity with an equal id.
            if (entity.getUniqueId().equals(stand.getUniqueId())) {
                stand = (ArmorStand) entity;
                return;
            }
        }
    }

    @Override
    public ArmorStand getStand() {
        return stand;
    }
}
