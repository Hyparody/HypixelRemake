package net.hypixel.bedwars.events;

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
import org.bukkit.inventory.PlayerInventory;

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
            ev.setCancelled(true);
            it.remove();
            ItemStack newIt = new ItemStack(item.getType());
            for (Entity ent : player.getNearbyEntities(2, 1, 2)) {
                if (ent instanceof Player) {
                    Player opl = (Player) ent;
                    BedwarsPlayer obpl = parent.getPlayerManager().getPlayer(opl);
                    if (obpl.getTeam() != bpl.getTeam()) return;
                    opl.getInventory().addItem(newIt);
                }
            }
//            player.getInventory().addItem(newIt);
        }
    }
}
