package net.hypixel.bedwars.items.dynamic;

import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.util.Vector;

import java.util.*;

public class ItemFireball extends DynamicItemHandler {

    Set<UUID> fired = new HashSet<>();

    public ItemFireball() {
        super(new ItemBuilder(Material.FIREBALL).setName("&fFireball").build());
    }

    @EventSubscription
    private void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;

        if (!matches(event.getPlayer().getInventory().getItemInMainHand()))
            return;

        Fireball fireball = (Fireball) event.getPlayer().getWorld()
                .spawnEntity(event.getPlayer().getEyeLocation().add(event.getPlayer().getLocation().getDirection().multiply(2.5)), EntityType.FIREBALL);

        fireball.setIsIncendiary(false);
        fireball.setVelocity(event.getPlayer().getLocation().getDirection());
        fireball.setYield(2);
        fired.add(fireball.getUniqueId());
    }

    @EventSubscription(priority = EventPriority.LOW) //So it executes first
    private void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Fireball) {
            event.setCancelled(true);
        }
    }

    @EventSubscription
    private void onImpact(EntityExplodeEvent event) {
        if (fired.remove(event.getEntity().getUniqueId())) {
            List<Material> unbreakable = new ArrayList<>();
            unbreakable.add(Material.BED_BLOCK);
            unbreakable.add(Material.STAINED_GLASS);
            unbreakable.add(Material.ENDER_STONE);
            event.blockList().removeIf(
                    b -> unbreakable.contains(b.getType())
                            || !b.hasMetadata("breakable")
            );
            event.getLocation().getWorld().getNearbyEntities(event.getLocation(), 10, 10, 10).forEach(e -> {
                e.setVelocity(e.getVelocity()
                        .add(e.getLocation()
                                .subtract(event.getEntity().getLocation())
                                .toVector()
                                .normalize()
                                .multiply(Math.max(0, 1.6 - (0.22 * e.getLocation().distance(event.getEntity().getLocation()))))).add(new Vector(0, 0.1, 0)));
            });
        }
    }
}
