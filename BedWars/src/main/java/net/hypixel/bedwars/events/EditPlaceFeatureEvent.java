package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.edit.MenuEdit;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.items.NBTUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

public class EditPlaceFeatureEvent implements Listener {
    private Bedwars parent;

    public EditPlaceFeatureEvent(Bedwars parent) {
        this.parent = parent;
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription
    public void onPlaceFeature(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemInHand();
        if (item == null) {
            return;
        }
        if ("features".equals(NBTUtils.getString(item, "editItem"))) {
            event.setCancelled(true);
            Location location = event.getBlock().getLocation();
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BELL, 10, 1);
            location.getWorld().strikeLightningEffect(location);
            new MenuEdit().open(player);
        }
    }
}
