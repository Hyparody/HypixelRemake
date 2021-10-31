package net.hypixel.gamemanager.lobby.objects.deliveryman;

import net.hypixel.gamemanager.hologram.Hologram;
import net.hypixel.npc.NPC;
import net.hypixel.npc.NPCManager;
import net.hypixel.npc.entity.impl.NPCHuman;
import org.bukkit.Location;

public class DeliveryMan {
    private NPC npc;
    private Hologram hologram;

    public DeliveryMan(Location loc) {
        this.npc = NPCManager.createNPC(NPCHuman.class);
        this.npc.onInteract(pl -> new MenuDeliveryMan().open(pl));
        this.npc.spawn(loc);
    }
}
