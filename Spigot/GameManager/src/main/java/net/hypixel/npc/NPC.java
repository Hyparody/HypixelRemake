package net.hypixel.npc;

import lombok.Getter;
import net.hypixel.npc.entity.NPCEntity;
import net.hypixel.npc.entity.impl.NPCHuman;
import org.bukkit.Location;

import java.util.UUID;

@Getter
public class NPC {
    private NPCEntity entity;
    private final UUID id = UUID.randomUUID();

    public NPC(String name) {
        entity = new NPCHuman(this, name);
    }

    /**
     * Spawns the NPC at the given location.
     *
     * @param location The location to spawn at.
     */
    public void spawn(Location location) {
        this.entity.spawn(location);
    }

    /**
     * Destroys the NPC.
     */
    public void destroy() {
        this.entity.destroy();
    }

    public void tick() {
        entity.tick();
    }

}
