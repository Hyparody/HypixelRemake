package net.hypixel.bedwars.items.dynamic;

import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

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
    private void onExplode(EntityExplodeEvent e) {
        if (primed.remove(e.getEntity().getUniqueId())) {
            List<Material> unbreakable = new ArrayList<>();
            unbreakable.add(Material.BED_BLOCK);
            unbreakable.add(Material.STAINED_GLASS);
            if (e.getEntityType() == EntityType.FIREBALL) {
                unbreakable.add(Material.ENDER_STONE);
            }
            e.blockList().removeIf(
                    b -> unbreakable.contains(b.getType())
                            || !b.hasMetadata("breakable")
            );
        }
    }
}
