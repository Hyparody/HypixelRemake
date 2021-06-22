package net.hypixel.util.items;

import lombok.Getter;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;
import java.util.function.Consumer;

@Getter
public class UsableItem {
    private UUID id = UUID.randomUUID();
    private ItemStack item;
    private Consumer<Player> run;

    public UsableItem(ItemStack item, Consumer<Player> run) {
        this.item = NBTUtils.setString(item, "clickId", id.toString());
        this.run = run;
        ItemManager.instance.register(this);

    }
}
