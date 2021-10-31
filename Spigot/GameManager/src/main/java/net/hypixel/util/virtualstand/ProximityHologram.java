package net.hypixel.util.virtualstand;

import net.minecraft.server.v1_12_R1.EntityArmorStand;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

public class ProximityHologram {
    private VirtualEntity<EntityArmorStand> entity;
    private final Set<UUID> tracked = new HashSet<>();
    private Function<Player, String> textProvider = null;

    private final double rangeSquared;

    public ProximityHologram(double range) {
        this.rangeSquared = range * range;
    }

    public void init(Location location) {
        if (entity != null) return;
        entity = new VirtualEntity<>(new EntityArmorStand(((CraftWorld) location.getWorld()).getHandle()));
        entity.setLocation(location);
        entity.getEntity().setMarker(true);
        entity.getEntity().setInvisible(true);
        entity.getEntity().setInvulnerable(true);
        entity.getEntity().setNoGravity(true);
        ((ArmorStand) entity.getEntity().getBukkitEntity()).setCollidable(false);
    }

    public Function<Player, String> getTextProvider() {
        return textProvider;
    }

    public void setTextProvider(Function<Player, String> textProvider) {
        this.textProvider = textProvider;
    }

    public Set<UUID> getTracked() {
        return new HashSet<>(tracked);
    }

    public void tick(Location location) {
        Set<UUID> trackedCopy = new HashSet<>(tracked);
        for (Player player : location.getWorld().getPlayers()) {
            if (player.getLocation().distanceSquared(location) <= rangeSquared) {
                if (!trackedCopy.remove(player.getUniqueId())) {
                    tracked.add(player.getUniqueId());
                    entity.sendSpawn(player);
                    if (textProvider != null) {
                        setText(player, textProvider.apply(player));
                    } else {
                        entity.sendMeta(player);
                    }
                }
            }
        }

        //Send despawn packets to the leftover players.
        for (UUID uuid : trackedCopy) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                entity.sendDestroy(player);
            }
        }

        //Remove them from tracked.
        tracked.removeAll(trackedCopy);
    }

    public void setText(String text) {
        text = ChatColor.translateAlternateColorCodes('&', text);
        entity.getEntity().setCustomName(text);
        entity.getEntity().setCustomNameVisible(true);

        tracked.removeIf(id -> {
            Player player = Bukkit.getPlayer(id);
            if (player == null) return true;
            entity.sendMeta(player);
            return false;
        });
    }

    /**
     * Set the text that a specific player will see.
     * @param player The player.
     * @param text The text.
     */
    public void setText(Player player, String text) {
        if (!tracked.contains(player.getUniqueId())) return;

        String oldText = entity.getEntity().getCustomName();
        boolean oldVisible = entity.getEntity().getCustomNameVisible();
        text = ChatColor.translateAlternateColorCodes('&', text);
        entity.getEntity().setCustomName(text);
        entity.getEntity().setCustomNameVisible(true);
        entity.sendMeta(player);
        entity.getEntity().setCustomName(oldText);
        entity.getEntity().setCustomNameVisible(oldVisible);
    }

    public void destroy() {
        //Send destroy packets to all in tracked.
        for (UUID uuid : tracked) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                entity.sendDestroy(player);
            }
        }

        tracked.clear();
        entity = null;
    }

    public ArmorStand getStand() {
        return (ArmorStand) entity.getEntity().getBukkitEntity();
    }
}
