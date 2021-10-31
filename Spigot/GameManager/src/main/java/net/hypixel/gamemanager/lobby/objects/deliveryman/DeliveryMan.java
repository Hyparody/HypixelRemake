package net.hypixel.gamemanager.lobby.objects.deliveryman;

import net.hypixel.gamemanager.hologram.Hologram;
import net.hypixel.gamemanager.hologram.HologramVirtual;
import net.hypixel.npc.NPC;
import net.hypixel.npc.NPCManager;
import net.hypixel.npc.entity.impl.NPCHuman;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.function.Function;

public class DeliveryMan {
    private NPC npc;
    private Hologram hologram;

    public DeliveryMan(Location loc) {
        this.npc = NPCManager.createNPC(NPCHuman.class);
        this.npc.onInteract(pl -> new MenuDeliveryMan().open(pl));
        this.npc.spawn(loc);
        HologramVirtual hologram = this.npc.createHologram();
//        hologram.addLine("Hytale Trailer").setTextProvider(new Function<Player, String>() {
//            private boolean color = false;
//            @Override
//            public String apply(Player player) {
//                return "&" + ((color = !color) ? 'f' : '6') + "Hytale Trailer";
//            }
//        }); TODO: Grav
        hologram.addLine("&bThe Spooky Man");
        hologram.addLine("&e&lRIGHT CLICK");
    }
}
