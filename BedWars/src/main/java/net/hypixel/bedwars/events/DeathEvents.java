package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.items.NBTUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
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
        Bukkit.getPluginManager().registerEvents(this, parent);
    }

    @EventHandler
    public void onDeath(EntityDamageEvent event) {
        if (event.getEntityType() != EntityType.PLAYER) {
            return;
        }
        Player player = (Player) event.getEntity();
        if (player.getHealth() - event.getDamage() < 1) {
            event.setCancelled(true);
            BedwarsPlayer bpl = parent.getPlayerManager().getPlayer(player);
            if (bpl != null) {
                bpl.die();
            }
        }
    }
}
