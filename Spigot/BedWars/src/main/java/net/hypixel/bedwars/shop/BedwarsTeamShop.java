package net.hypixel.bedwars.shop;

import lombok.Getter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.shop.menus.MenuShop;
import net.hypixel.bedwars.shop.menus.MenuTeamShop;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.gamemanager.hologram.HologramVirtual;
import net.hypixel.npc.NPC;
import net.hypixel.npc.NPCManager;
import net.hypixel.npc.entity.impl.NPCVillager;
import net.hypixel.util.entity.EntityRef;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class BedwarsTeamShop {
    private NPC npc;

    private final Bedwars game;
    @Getter
    private final BedwarsTeam team;

    public BedwarsTeamShop(Bedwars game, BedwarsTeam team) {
        this.game = game;
        this.team = team;

        this.npc = NPCManager.createNPC(NPCVillager.class);
        this.npc.onInteractCancel(pl -> {
            BedwarsPlayer bedwarsPlayer = game.getPlayerManager().getPlayer(pl);
            if (bedwarsPlayer == null)
                return true;
            if (bedwarsPlayer.getState() != BedwarsPlayer.PlayerState.PLAYING)
                return true;
            new MenuTeamShop(bedwarsPlayer.getTeam()).open(pl);
            return true;
        });
    }

    /**
     * Creates the entities associated with the shop
     */
    public void createEntity(Location location) {
        despawnEntity();
        this.npc.spawn(location);

        HologramVirtual holo = this.npc.createHologram();
        holo.addLine("&e&lRIGHT CLICK");
        holo.addLine("&bTEAM SHOP");
    }

    /**
     * Destroys the entities associated with the shop
     */
    public void despawnEntity() {
        npc.destroy();
    }
}
