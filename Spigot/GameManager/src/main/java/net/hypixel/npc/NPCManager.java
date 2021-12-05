package net.hypixel.npc;

import net.hypixel.npc.entity.NPCEntity;
import net.hypixel.npc.entity.SkinnableNPCEntity;
import net.hypixel.npc.entity.impl.NPCHuman;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.*;

/**
 * Manage all NPCs on the server
 */
public class NPCManager {
    public static final NPCManager instance = new NPCManager();

    /**
     * All NPCs with their associated UUIDs
     */
    public final Map<UUID, NPC> npcMap = new HashMap<>();

    /**
     * Private constructor since there should only ever be one instance
     */
    private NPCManager() {
        Scheduler.scheduleSyncRepeatingTaskT(this::tick, 0, 1);
        EventSubscriptions.instance.subscribe(this, NPCManager.class);
    }

    /**
     * Create an NPC with a specific entity type
     *
     * @param clazz NPC entity type class
     * @return NPC
     */
    public static NPC createNPC(Class<? extends NPCEntity> clazz) {
        if (SkinnableNPCEntity.class.isAssignableFrom(clazz)) {
            return new SkinnableNPC(clazz.asSubclass(SkinnableNPCEntity.class));
        }
        return new NPC(clazz);
    }

    /**
     * Register an existing NPC (should be called from within NPC)
     *
     * @param npc NPC to register
     */
    public void register(NPC npc) {
        this.npcMap.put(npc.getId(), npc);
    }

    public void tick() {
        for (NPC value : npcMap.values()) {
            value.tick();
        }
    }

    /**
     * Send skin packets on join after 1 second to allow for time
     * before the first rendered frame.
     *
     * @param ev Join event
     */
    @EventSubscription
    public void onJoin(PlayerJoinEvent ev) {
        Scheduler.scheduleSyncDelayedTaskT(() -> {
            List<NPCHuman> toRemove = new ArrayList<>();
            for (NPC value : npcMap.values()) {
                NPCEntity ent = value.getEntity();
                if (ent instanceof NPCHuman) {
                    ((NPCHuman) ent).getSkinTracker().updateViewerNoSpawn(ev.getPlayer());
                }
            }
        }, 20);
    }

    /**
     * Handle right click
     *
     * @param ev Interact Event
     */
    @EventSubscription
    public void onInteract(PlayerInteractEntityEvent ev) {
        if (ev.getRightClicked() == null) return; // ??
        NPC npc = npcMap.get(ev.getRightClicked().getUniqueId());
        if (npc == null) return;
        npc.interact(ev);
    }
}
