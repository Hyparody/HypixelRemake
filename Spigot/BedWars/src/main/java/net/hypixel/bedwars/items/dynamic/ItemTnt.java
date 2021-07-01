package net.hypixel.bedwars.items.dynamic;

import net.hypixel.bedwars.explosion.Explosion;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;

import java.util.*;

public class ItemTnt extends DynamicItemHandler {

    private Set<UUID> primed = new HashSet<>();

    public ItemTnt() {
        super(new ItemBuilder(Material.TNT).build());
    }

    @EventSubscription
    private void onPlace(BlockPlaceEvent event) {
        if (!matches(event.getPlayer().getInventory().getItemInMainHand())) {
            return;
        }
        event.getBlockPlaced().setType(Material.AIR);
        TNTPrimed tnt = (TNTPrimed) event.getBlockPlaced().getWorld().spawnEntity(event.getBlockPlaced().getLocation().add(0.5, 0, 0.5), EntityType.PRIMED_TNT);
        primed.add(tnt.getUniqueId());
    }

    @EventSubscription
    private void onExplode(ExplosionPrimeEvent e) {
        if (primed.remove(e.getEntity().getUniqueId())) {
            e.setCancelled(true);
            Set<Material> unbreakable = new HashSet<>();
            unbreakable.add(Material.BED_BLOCK);
            unbreakable.add(Material.STAINED_GLASS);
            Explosion.create(e.getEntity().getLocation(), e.getRadius() * 2.4,
                    (b) -> b.hasMetadata("breakable") && !unbreakable.contains(b.getType()) || b.getType() == Material.AIR);
            e.getEntity().getWorld().createExplosion(
                    e.getEntity().getLocation().getX(),
                    e.getEntity().getLocation().getY(),
                    e.getEntity().getLocation().getZ(),
                    5f, false, false);
            //TODO knockback
        }
    }
}
