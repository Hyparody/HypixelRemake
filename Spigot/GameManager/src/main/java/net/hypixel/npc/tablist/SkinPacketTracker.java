package net.hypixel.npc.tablist;

import com.google.common.base.Preconditions;
import net.hypixel.npc.Skin;
import net.hypixel.npc.entity.impl.NPCHuman;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handles and synchronizes add and remove packets for Player type NPC's in order to properly apply the NPC skin.
 *
 * <p>
 * Used as one instance per NPC entity.
 * </p>
 */
public class SkinPacketTracker {
    private final NPCHuman entity;
    private final Map<UUID, PlayerEntry> inProgress = new HashMap<UUID, PlayerEntry>(Bukkit.getMaxPlayers() / 2);
    private final boolean isRemoved = false;
    private Skin skin;

    /**
     * Constructor.
     *
     * @param entity The skinnable entity the instance belongs to.
     */
    public SkinPacketTracker(NPCHuman entity) {
        Preconditions.checkNotNull(entity);

        this.entity = entity;
        this.skin = entity.getSkin();

        if (LISTENER == null) {
            LISTENER = new PlayerListener();
            EventSubscriptions.instance.subscribe(LISTENER, PlayerListener.class);
        }
    }

    /**
     * Get the NPC skin.
     */
    public Skin getSkin() {
        return skin;
    }

    /**
     * Notify the tracker that a remove packet has been sent to the specified player.
     *
     * @param playerId The ID of the player.
     */
    void notifyRemovePacketCancelled(UUID playerId) {
        inProgress.remove(playerId);
    }

    /**
     * Notify the tracker that a remove packet has been sent to the specified player.
     *
     * @param playerId The ID of the player.
     */
    void notifyRemovePacketSent(UUID playerId) {
        PlayerEntry entry = inProgress.get(playerId);
        if (entry == null)
            return;

        if (entry.removeCount == 0)
            return;

        entry.removeCount -= 1;
        if (entry.removeCount == 0) {
            inProgress.remove(playerId);
        } else {
            scheduleRemovePacket(entry);
        }
    }

    /**
     * Invoke when the NPC entity is spawned.
     */
    public void onSpawnNPC() {
        double viewDistance = 100D;
        updateNearbyViewers(viewDistance);
    }

    private void scheduleRemovePacket(final PlayerEntry entry) {
        if (isRemoved)
            return;

        entry.removeTask = Scheduler.scheduleSyncDelayedTaskT(() -> TAB_LIST_REMOVER.sendPacket(entry.player, entity), PACKET_DELAY_REMOVE);
    }

    private void scheduleRemovePacket(PlayerEntry entry, int count) {
        entry.removeCount = count;
        scheduleRemovePacket(entry);
    }

    /**
     * Send skin related packets to all nearby players within the specified block radius.
     *
     * @param radius The radius.
     */
    public void updateNearbyViewers(double radius) {
        radius *= radius;

        org.bukkit.World world = entity.player.getBukkitEntity().getWorld();
        Player from = entity.player.getBukkitEntity();
        Location location = from.getLocation();

        for (Player player : world.getPlayers()) {
            if (player == null || player.hasMetadata("NPC"))
                continue;

            player.getLocation(CACHE_LOCATION);
            if (!player.canSee(from) || !location.getWorld().equals(CACHE_LOCATION.getWorld()))
                continue;

            if (location.distanceSquared(CACHE_LOCATION) > radius)
                continue;
            updateViewer(player);
        }
    }

    /**
     * Send skin related packets to a player.
     *
     * @param player The player.
     */
    public void updateViewer(final Player player) {
        Preconditions.checkNotNull(player);

        if (isRemoved || player.hasMetadata("NPC"))
            return;

        PlayerEntry entry = inProgress.get(player.getUniqueId());
        if (entry != null) {
            entry.cancel();
        } else {
            entry = new PlayerEntry(player);
        }

        TAB_LIST_REMOVER.cancelPackets(player, entity);

        inProgress.put(player.getUniqueId(), entry);
        entity.sendFullSpawn(player);

        scheduleRemovePacket(entry, 2);
    }

    public void updateViewerNoSpawn(final Player player) {
        Preconditions.checkNotNull(player);

        if (player.hasMetadata("NPC"))
            return;

        PlayerEntry entry = inProgress.get(player.getUniqueId());
        if (entry != null) {
            entry.cancel();
        } else {
            entry = new PlayerEntry(player);
        }

        TAB_LIST_REMOVER.cancelPackets(player, entity);

        inProgress.put(player.getUniqueId(), entry);
        entity.sendTabAdd(player);

        scheduleRemovePacket(entry, 2);
    }

    private class PlayerEntry {
        Player player;
        int removeCount;
        int removeTask = -1;

        PlayerEntry(Player player) {
            this.player = player;
        }

        // cancel previous packet tasks so they do not interfere with
        // new tasks
        void cancel() {
            if (removeTask != -1) {
                Bukkit.getScheduler().cancelTask(removeTask);
            }
            removeCount = 0;
        }
    }

    private static class PlayerListener implements Listener {
        @EventSubscription
        private void onPlayerQuit(PlayerQuitEvent event) {
            // this also causes any entries in the "inProgress" field to
            // be removed.
            TAB_LIST_REMOVER.cancelPackets(event.getPlayer());
        }
    }

    private static final Location CACHE_LOCATION = new Location(null, 0, 0, 0);
    private static PlayerListener LISTENER;
    private static final int PACKET_DELAY_REMOVE = 2;
    public static final TablistRemover TAB_LIST_REMOVER = new TablistRemover();
}