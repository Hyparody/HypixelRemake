package net.hypixel.npc.entity;

import net.hypixel.npc.NPC;
import org.bukkit.Location;

import java.util.UUID;

public abstract class NPCEntity {
    protected NPC parent;

    public NPCEntity(NPC parent) {
        this.parent = parent;
    }

    public abstract void spawn(Location location);

    public abstract void destroy();

    public abstract void teleport(Location location);

    public void tick() {}

    public abstract boolean isThis(UUID id);
}
