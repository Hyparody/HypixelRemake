package net.hypixel.npc;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.npc.entity.NPCEntity;
import net.hypixel.npc.entity.SkinnableNPCEntity;

@Getter
@Setter
public class SkinnableNPC extends NPC {
    private Skin skin = Skin.DEFAULT;

    public SkinnableNPC(Class<? extends SkinnableNPCEntity> clazz) {
        super(clazz);
    }
}
