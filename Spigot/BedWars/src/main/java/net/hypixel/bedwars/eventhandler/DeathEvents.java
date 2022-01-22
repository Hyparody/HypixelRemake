package net.hypixel.bedwars.eventhandler;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.message.KillMessages;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.network.base.game.GameState;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class DeathEvents {
    private Bedwars parent;

    public DeathEvents(Bedwars parent) {
        this.parent = parent;
        EventSubscriptions.instance.subscribe(this, DeathEvents.class);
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
        if (event.isCancelled())
            return;
        if (parent.getGameState() != GameState.GAME) {
            event.setCancelled(true);
            return;
        }
        if (event.getEntityType() != EntityType.PLAYER) {
            return;
        }
        Player player = (Player) event.getEntity();
        if (player.getHealth() - event.getFinalDamage() < 1) {
            event.setCancelled(true);
            BedwarsPlayer bpl = parent.getPlayerManager().getPlayer(player);
            BedwarsPlayer bplk = null;
            if (bpl != null) {
                boolean finalKill = bpl.getTeam().getBed().isBroken();

                String message = null;
                if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
                    EntityDamageByEntityEvent ebee = (EntityDamageByEntityEvent) event;
                    Entity damager = ebee.getDamager();
                    if (damager instanceof Player) {
                        Player killer = (Player) damager;
                        bplk = parent.getPlayerManager().getPlayer(killer);
                        message = KillMessages.defaultMessage.getMessage(
                                KillMessages.KillMessageType.MELEE,
                                bpl.getDisplayName(),
                                bplk.getDisplayName(),
                                finalKill
                        );
                    } else if (damager instanceof IronGolem) {
                        IronGolem golem = (IronGolem) damager;
                        String name = golem.getName();
                        Player killer = Bukkit.getPlayer(name);
                        bplk = parent.getPlayerManager().getPlayer(killer);

                        message = KillMessages.defaultMessage.getMessage(
                                KillMessages.KillMessageType.GOLEM,
                                bpl.getDisplayName(),
                                bplk.getDisplayName(),
                                finalKill
                        );
                    }
                }
                if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
                    GamePlayer lastDamager = bpl.getLastDamager();
                    if (lastDamager != null) {
                        bplk = (BedwarsPlayer) lastDamager;

                        message = KillMessages.defaultMessage.getMessage(
                                KillMessages.KillMessageType.FALL_DAMAGE,
                                bpl.getDisplayName(),
                                bplk.getDisplayName(),
                                finalKill
                        );
                    }
                }
                if (message == null) {
                    message = bpl.getDisplayName() + "&7 died." + (finalKill ? " &b&lFINAL KILL" : "");
                }
                bpl.die();
                parent.broadcast(message);

                if (bplk != null)
                    if (finalKill) {
                        bplk.stats.finalKills.set(bplk.stats.finalKills.get() + 1);
                    } else {
                        bplk.stats.kills.set(bplk.stats.kills.get() + 1);
                    }
            }
        }
    }
}
