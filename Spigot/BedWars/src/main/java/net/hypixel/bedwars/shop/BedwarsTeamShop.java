package net.hypixel.bedwars.shop;

import lombok.Getter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.shop.menus.MenuTeamShop;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.util.entity.EntityRef;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class BedwarsTeamShop {
    private EntityRef<Villager> villagerWeakReference = new EntityRef<>(null);
    private EntityRef<ArmorStand> entity2 = new EntityRef<>(null);

    private final Bedwars game;
    @Getter
    private final BedwarsTeam team;

    public BedwarsTeamShop(Bedwars game, BedwarsTeam team) {
        this.game = game;
        this.team = team;
    }

    /**
     * Creates the entities associated with the shop
     */
    public void createEntity(Location location) {
        despawnEntity();
        Villager v = (Villager) location.getWorld().spawnEntity(location, EntityType.VILLAGER);
        villagerWeakReference = new EntityRef<>(v);
        v.setInvulnerable(true);
        v.setAI(false);
        v.setProfession(Villager.Profession.BLACKSMITH);
        v.setCustomNameVisible(true);
        v.setCustomName(ChatColor.YELLOW + "" + ChatColor.BOLD + "RIGHT CLICK");
        v.setCollidable(false);
        v.setSilent(true);

        ArmorStand stand;
        entity2 = new EntityRef<>((stand = (ArmorStand) location.getWorld().spawnEntity(location.add(0, 2.3, 0), EntityType.ARMOR_STAND)));
        stand.setVisible(false);
        stand.setMarker(true);
        stand.setGravity(false);
        stand.setCustomNameVisible(true);
        stand.setCustomName(ChatColor.AQUA + "TEAM SHOP");

        EventSubscriptions.instance.subscribe(this);
    }

    /**
     * Destroys the entities associated with the shop
     */
    public void despawnEntity() {
        Entity e = villagerWeakReference.get();
        if (e != null) e.remove();
        e = entity2.get();
        if (e != null) e.remove();
    }

    @EventSubscription
    private void onClick(PlayerInteractEntityEvent e) {
        Villager v = villagerWeakReference.get();
        if (v == null)
            return;
        if (!e.getRightClicked().getUniqueId().equals(v.getUniqueId()))
            return;

        Player player = e.getPlayer();
        BedwarsPlayer bedwarsPlayer = game.getPlayerManager().getPlayer(player);
        if (bedwarsPlayer == null)
            return;
        if (bedwarsPlayer.getState() != BedwarsPlayer.PlayerState.PLAYING)
            return;

        e.setCancelled(true);

        //Open Menu
        new MenuTeamShop(bedwarsPlayer.getTeam()).open(e.getPlayer());
    }
}
