package net.hypixel.npc.entity;

import net.hypixel.npc.NPC;
import net.hypixel.npc.Skin;
import net.hypixel.npc.SkinnableNPC;

public abstract class SkinnableNPCEntity extends NPCEntity {
    public SkinnableNPCEntity(NPC parent) {
        super(parent);

        if (!(parent instanceof SkinnableNPC))
            throw new IllegalArgumentException("Tried to create SkinnableNPCEntity for non-skinnable NPC");
    }

    protected Skin getSkin() {
        return ((SkinnableNPC) parent).getSkin();
    }
}
