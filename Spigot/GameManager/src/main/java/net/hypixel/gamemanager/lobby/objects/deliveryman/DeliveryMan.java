package net.hypixel.gamemanager.lobby.objects.deliveryman;

import net.hypixel.gamemanager.hologram.Hologram;
import net.hypixel.gamemanager.hologram.HologramVirtual;
import net.hypixel.npc.NPC;
import net.hypixel.npc.NPCManager;
import net.hypixel.npc.Skin;
import net.hypixel.npc.SkinnableNPC;
import net.hypixel.npc.entity.impl.NPCHuman;
import org.bukkit.Location;

public class DeliveryMan {
    private SkinnableNPC npc;
    private Hologram hologram;

    public DeliveryMan(Location loc) {
        this.npc = (SkinnableNPC) NPCManager.createNPC(NPCHuman.class);
        this.npc.onInteract(pl -> new MenuDeliveryMan().open(pl));
//        this.npc.setSkin(new Skin());
        this.npc.spawn(loc);
        ((NPCHuman) this.npc.getEntity()).setHideNameTag(true);
        HologramVirtual hologram = this.npc.createHologram();
        hologram.addLine("&e&lRIGHT CLICK");
        hologram.addLine("&bThe Spooky Man");
//        hologram.addLine("Hytale Trailer").setTextProvider(new Function<Player, String>() {
//            private boolean color = false;
//            @Override
//            public String apply(Player player) {
//                return "&" + ((color = !color) ? 'f' : '6') + "Hytale Trailer";
//            }
//        }); TODO: Grav
    }
}
