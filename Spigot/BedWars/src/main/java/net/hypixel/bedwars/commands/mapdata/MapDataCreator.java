package net.hypixel.bedwars.commands.mapdata;

import lombok.Getter;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

@Getter
public class MapDataCreator {
    private Location pos1;
    private Location pos2;

    public MapDataCreator() {
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription
    public void onInteract(PlayerInteractEvent ev) {
        if (ev.getItem() == null) return;
        if (ev.getItem().getType() == Material.WOOD_SPADE) {
            if (ev.getAction() == Action.LEFT_CLICK_BLOCK) {
                pos1 = ev.getClickedBlock().getLocation();
                ev.getPlayer().sendMessage("Pos1 set");
            }
            if (ev.getAction() == Action.RIGHT_CLICK_BLOCK) {
                pos2 = ev.getClickedBlock().getLocation();
                ev.getPlayer().sendMessage("Pos2 set");
            }
            ev.setCancelled(true);
        }
    }

    public void finish() {
        EventSubscriptions.instance.unSubscribeAll(this);
    }
}
