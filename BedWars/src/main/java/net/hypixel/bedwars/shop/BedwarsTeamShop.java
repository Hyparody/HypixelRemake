package net.hypixel.bedwars.shop;

import lombok.Getter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import java.lang.ref.WeakReference;

public class BedwarsTeamShop {
    WeakReference<Villager> villagerWeakReference = new WeakReference<>(null);
    private Bedwars game;
    @Getter
    private BedwarsTeam team;

    public BedwarsTeamShop(Bedwars game, BedwarsTeam team) {
        this.game = game;
        this.team = team;
    }

    public void createEntity(Location location) {
        despawnEntity();
        Villager v = (Villager) location.getWorld().spawnEntity(location, EntityType.VILLAGER);
        villagerWeakReference = new WeakReference<>(v);
        v.setInvulnerable(true);
        v.setAI(false);
        v.setProfession(Villager.Profession.NITWIT);
        v.setCustomNameVisible(true);
        v.setCustomName(ChatColor.GREEN + "Team Upgrades");
        v.setCollidable(false);
        v.setSilent(true);
        EventSubscriptions.instance.subscribe(this);
    }

    public void despawnEntity() {
        Villager v = villagerWeakReference.get();
        if(v != null) v.remove();
    }

    @EventSubscription
    private void onClick(PlayerInteractEntityEvent e) {
        Villager v = villagerWeakReference.get();
        if(v == null)
            return;
        if(!e.getRightClicked().getUniqueId().equals(v.getUniqueId()))
            return;
        e.setCancelled(true);

        //Open Menu
        new MenuTeamShop(game, this).open(e.getPlayer());
    }
}
