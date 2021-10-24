package net.hypixel.npc;

import net.hypixel.util.tasks.Scheduler;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NPCManager {
    private final Map<UUID, NPC> npcMap = new HashMap<>();

    public NPCManager() {
        Scheduler.scheduleSyncRepeatingTaskT(this::tick, 0, 1);
    }

    public void tick() {
        for (NPC value : npcMap.values()) {
            value.tick();
        }
    }
}
