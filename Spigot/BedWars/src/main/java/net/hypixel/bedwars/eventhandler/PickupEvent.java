package net.hypixel.bedwars.eventhandler;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.items.NBTUtils;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;

public class PickupEvent {
    private Bedwars parent;

    public PickupEvent(Bedwars parent) {
        this.parent = parent;
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription
    public void onItemPickup(EntityPickupItemEvent ev) {
        if (ev.getEntityType() != EntityType.PLAYER) return;

        Player player = (Player) ev.getEntity();
        BedwarsPlayer bpl = parent.getPlayerManager().getPlayer(player);

        Item it = ev.getItem();
        ItemStack item = it.getItemStack();
        if (NBTUtils.hasTag(item, "gen")) {
            item.setItemMeta(NBTUtils.remove(item, "gen").getItemMeta());
            if (shouldSplit(item)) {
                for (Entity ent : it.getNearbyEntities(2, 1, 2)) {
                    if (player.getUniqueId().equals(ent.getUniqueId()))
                        continue;
                    if (ent instanceof Player) {
                        Player opl = (Player) ent;
                        BedwarsPlayer obpl = parent.getPlayerManager().getPlayer(opl);
                        if (obpl.getTeam() != bpl.getTeam()) continue;
                        opl.getInventory().addItem(item);
                    }
                }
            }
        }
    }

    private boolean shouldSplit(ItemStack item) {
        return (item.getType() == Material.IRON_INGOT || item.getType() == Material.GOLD_INGOT);
    }
}
