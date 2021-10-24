package net.hypixel.npc;

import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NPCManager {
    public static final NPCManager instance = new NPCManager();

    private final Map<UUID, NPC> npcMap = new HashMap<>();

    public NPCManager() {
        Scheduler.scheduleSyncRepeatingTaskT(this::tick, 0, 1);
        EventSubscriptions.instance.subscribe(this, NPCManager.class);
    }

    public void register(NPC npc) {
        this.npcMap.put(npc.getId(), npc);
    }

    public void tick() {
        for (NPC value : npcMap.values()) {
            value.tick();
        }
    }

    @EventSubscription
    public void onInteract(PlayerInteractEntityEvent ev) {
        if (ev.getRightClicked() == null) return; // ??
        System.out.println("Called event with uuid " + ev.getRightClicked().getUniqueId());
        NPC npc = npcMap.get(ev.getRightClicked().getUniqueId());
        if (npc == null) return;
        System.out.println("UUID matched.");
        npc.interact(ev);
    }
}
