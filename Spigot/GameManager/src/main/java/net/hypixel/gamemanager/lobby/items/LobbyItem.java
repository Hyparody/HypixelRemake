package net.hypixel.gamemanager.lobby.items;

import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.items.NBTUtils;
import net.hypixel.util.registry.Registry;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;

public class LobbyItem {

    public static final String NBT_KEY = "lobby_item";

    public static final Registry<String, LobbyItem> REGISTRY = new Registry<>();

    private final String identifier;
    private final ItemStack itemStack;
    private final boolean nbt;

    private Consumer<Player> action = null;

    public LobbyItem(String identifier, ItemStack itemStack, boolean nbt) {
        this.identifier = identifier;
        if (nbt) {
            this.itemStack = addNBT(itemStack, identifier);
        } else {
            this.itemStack = itemStack;
        }
        this.nbt = nbt;
    }

    public LobbyItem(String identifier, ItemStack itemStack) {
        this(identifier, itemStack, true);
    }

    // remove for other uses?
    public LobbyItem setAction(Consumer<Player> action) {
        this.action = action;
        return this;
    }

    public Consumer<Player> getAction() {
        return action;
    }

    /**
     * Returns true if this item uses NBT tags and the tags match, or if the items are similar.
     */
    public boolean matches(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) return false;
        if (nbt) {
            return identifier.equals(NBTUtils.getString(stack, NBT_KEY));
        }
        return stack.isSimilar(itemStack);
    }

    public ItemStack getItem() {
        return itemStack;
    }

    public String getIdentifier() {
        return identifier;
    }

    public boolean isNBT() {
        return nbt;
    }

    public LobbyItem register() {
        EventSubscriptions.instance.subscribe(this, getClass()); // remove for other uses
        return REGISTRY.register(identifier, this);
    }

    @EventSubscription
    private void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (matches(event.getItem())) {
            if (action != null) {
                event.setCancelled(true);
                action.accept(event.getPlayer());
            }
        }
    }

    private static ItemStack addNBT(ItemStack stack, String identifier) {
        return NBTUtils.setString(stack, NBT_KEY, identifier);
    }
}
