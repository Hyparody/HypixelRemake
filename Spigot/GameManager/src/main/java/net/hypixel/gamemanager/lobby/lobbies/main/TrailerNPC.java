package net.hypixel.gamemanager.lobby.lobbies.main;

import net.hypixel.gamemanager.hologram.HologramVirtual;
import net.hypixel.gamemanager.lobby.objects.Constants;
import net.hypixel.npc.NPCManager;
import net.hypixel.npc.Skin;
import net.hypixel.npc.SkinnableNPC;
import net.hypixel.npc.entity.impl.NPCHuman;
import net.hypixel.util.LocationUtil;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class TrailerNPC {
    public SkinnableNPC trailerNPC;

    public TrailerNPC(Location location) {
        System.out.println("Trailer NPC location: " + location);

        this.trailerNPC = (SkinnableNPC) NPCManager.createNPC(NPCHuman.class);
        this.trailerNPC.setSkin(new Skin(
                "eyJ0aW1lc3RhbXAiOjE1NDQzODMwNzg3MDksInByb2ZpbGVJZCI6ImY3Yzc3ZDk5OWYxNTRhNjZhODdkYzRhNTFlZjMwZDE5IiwicHJvZmlsZU5hbWUiOiJoeXBpeGVsIiwic2lnbmF0dXJlUmVxdWlyZWQiOnRydWUsInRleHR1cmVzIjp7IlNLSU4iOnsidXJsIjoiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS8yNDdjMDU4ODQ1ZjNiNmQwMzQ4YWFlNTZiNmFhMWE2MWM0NjlkODRjYmFiYTA0ODE2NDA1MGExZDMzNWQ2ZWEwIn19fQ==",
                "fV2+IF6cbJxKASMhdfzekXzOyvJoyogCqinjD0LIUoy96K9B+FyXYbJTT9uc1CKDDiFiXYPAacU0otQYyQSbUsmHEbZjSEDoedHf+cri7/lrIQcALY5O/x3UOISUFaTvE0BWJ6m3kYZdHe6Jo4YRrFoeT7ydNdrl22daTLSVEbo6IPsZzvhtjB13wL1CLyT/KBRDd1EOTSo0Y6s5m6IlVQvrTHfDA7Cqk5vUIFCY3rgVAU2YIUMXHGusj8TGaFIUJq0AirV13BXBr0HmjJNIQ/kC1rZ2dCWyFowdcc858aDa5lvoMLXjfw/DuWMgYtbgO/p9ezVRoajOYPV4s8aeB5KZdxTfeqGaUod8ZSQeO/z4sRI+PwHU+G+fk6HcUCoNE94m3EpvGww5xDnDBdd13yv4p0Fo3xyjapXwdags4cUnFnDo0vV4Q/rwTOwbhyCwP/Dd6lpHIEVQSaJn4AgAwvbe2xcPZMX8+y+esV20zNrTuWdeXIY/eSNEydmEoNMBhOR5zhyFtIcnB1uiWYNzuM+z05ykWnMX86R0lyqoEEmTVk2aV2IIRghRKGVOtM7SrpKdxYozEDtzDgiijS3fcbtLcZ1ss/oNotOP53hQhhFVl4J+KXUs/NMXlJBALHHgHvDjZ8IZ2/RwZKhqpcTW/n4RIrR3Rg+fQ5nnsLG0rZQ="
        ));
        this.trailerNPC.onInteract(Constants.HYTALE_TRAILER_BOOK::open);
        this.trailerNPC.spawn(location);
        ((NPCHuman) this.trailerNPC.getEntity()).setHideNameTag(true);
        HologramVirtual hologram = this.trailerNPC.createHologram();
        hologram.addLine("&e&lFIRST LOOK TRAILER");
        hologram.addLine("&b&lHYTALE");

//        Scheduler.scheduleSyncRepeatingTaskT(() -> {
//            if (Bukkit.getOnlinePlayers().isEmpty()) return;
//            Player pl = Bukkit.getOnlinePlayers().iterator().next();
//
//            this.trailerNPC.spawn(LocationUtil.face(location, pl.getLocation()));
//        }, 20, 20);
    }
}
