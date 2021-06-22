package net.hypixel.util.items;

import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ItemManager {
    public static ItemManager instance = new ItemManager();

    private Map<UUID, UsableItem> registeredItems = new HashMap<>();

    private ItemManager() {
        EventSubscriptions.instance.subscribe(this);
    }

    public void register(UsableItem usableItem) {
        registeredItems.put(usableItem.getId(), usableItem);
    }


    @EventSubscription
    public void onClick(PlayerInteractEvent e) {
        ItemStack citem = e.getItem();
        String id = NBTUtils.getString(citem, "clickId");
        if (id == null) {
            return;
        }
        UUID uuid = UUID.fromString(id);
        UsableItem ui = registeredItems.get(uuid);
        if (ui == null) {
            return;
        }
        ui.getRun().accept(e.getPlayer());
    }
}
