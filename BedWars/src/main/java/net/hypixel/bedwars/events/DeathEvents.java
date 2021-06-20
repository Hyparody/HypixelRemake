package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.message.KillMessages;
import net.hypixel.gamemanager.HypixelPlayer;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.items.NBTUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

public class DeathEvents implements Listener {
    private Bedwars parent;

    public DeathEvents(Bedwars parent) {
        this.parent = parent;
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription
    public void onEde(EntityDamageByEntityEvent event) {
        if (event.getEntityType() != EntityType.PLAYER) {
            return;
        }
        Player player = (Player) event.getEntity();
        BedwarsPlayer bpl = parent.getPlayerManager().getPlayer(player);
        Entity damager = event.getDamager();
        if (damager instanceof Player) {
            Player killer = (Player) damager;
            BedwarsPlayer bplk = parent.getPlayerManager().getPlayer(killer);
            bpl.setLastDamager(bplk);
        }
    }

    @EventSubscription
    public void onDeath(EntityDamageEvent event) {
        if (event.getEntityType() != EntityType.PLAYER) {
            return;
        }
        Player player = (Player) event.getEntity();
        if (player.getHealth() - event.getDamage() < 1) {
            event.setCancelled(true);
            BedwarsPlayer bpl = parent.getPlayerManager().getPlayer(player);
            if (bpl != null) {
                String message = null;
                if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
                    EntityDamageByEntityEvent ebee = (EntityDamageByEntityEvent) event;
                    Entity damager = ebee.getDamager();
                    if (damager instanceof Player) {
                        Player killer = (Player) damager;
                        BedwarsPlayer bplk = parent.getPlayerManager().getPlayer(killer);
                        message = KillMessages.defaultMessage.getMessage(
                                KillMessages.KillMessageType.MELEE,
                                bpl.getDisplayName(),
                                bplk.getDisplayName()
                        );
                    } else if (damager instanceof IronGolem) {
                        IronGolem golem = (IronGolem) damager;
                        String name = golem.getName();
                        Player killer = Bukkit.getPlayer(name);
                        BedwarsPlayer bplk = parent.getPlayerManager().getPlayer(killer);

                        message = KillMessages.defaultMessage.getMessage(
                                KillMessages.KillMessageType.GOLEM,
                                bpl.getDisplayName(),
                                bplk.getDisplayName()
                        );
                    }
                }
                if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
                    HypixelPlayer lastDamager = bpl.getLastDamager();
                    if (lastDamager != null) {
                        message = KillMessages.defaultMessage.getMessage(
                                KillMessages.KillMessageType.FALL_DAMAGE,
                                bpl.getDisplayName(),
                                lastDamager.getDisplayName()
                        );
                    }
                }
                if (message == null) {
                    message = bpl.getDisplayName() + "§7 died.";
                }
                bpl.die();
                parent.broadcast(message);
            }
        }
    }
}
