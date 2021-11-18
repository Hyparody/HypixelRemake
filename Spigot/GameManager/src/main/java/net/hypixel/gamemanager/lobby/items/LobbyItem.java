package net.hypixel.gamemanager.lobby.items;

import net.hypixel.gamemanager.GameManager;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.items.ItemUtils;
import net.hypixel.util.items.NBTUtils;
import net.hypixel.util.registry.Registry;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;
import java.util.function.Function;

public class LobbyItem {
    public static final String NBT_KEY = "lobby_item";

    public static final Registry<String, LobbyItem> REGISTRY = new Registry<>();

    private final String identifier;
    private ItemStack itemStack;
    private Function<LobbyPlayer<?>, ItemStack> itemGenerator;
    private final boolean nbt;

    private Consumer<LobbyPlayer<?>> action = null;

    public LobbyItem(String identifier, ItemStack itemStack, boolean nbt) {
        this.identifier = identifier;
        if (nbt) {
            this.itemStack = addNBT(itemStack, identifier);
        } else {
            this.itemStack = itemStack;
        }
        this.nbt = nbt;
        EventSubscriptions.instance.subscribe(this, LobbyItem.class);
    }
    public LobbyItem(String identifier, Function<LobbyPlayer<?>, ItemStack> itemGenerator, boolean nbt) {
        this.identifier = identifier;
        if (nbt) {
            this.itemGenerator = pl -> addNBT(itemGenerator.apply(pl), identifier);
        } else {
            this.itemGenerator = itemGenerator;
        }
        this.nbt = nbt;
        EventSubscriptions.instance.subscribe(this, LobbyItem.class);
    }


    public LobbyItem(String identifier, ItemStack itemStack) {
        this(identifier, itemStack, true);
    }
    public LobbyItem(String identifier, Function<LobbyPlayer<?>, ItemStack> itemGenerator) {
        this(identifier, itemGenerator, true);
    }

    // remove for other uses?
    public LobbyItem setAction(Consumer<LobbyPlayer<?>> action) {
        this.action = action;
        return this;
    }

    public Consumer<LobbyPlayer<?>> getAction() {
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

    public ItemStack getItem(LobbyPlayer<?> pl) {
        return itemStack == null ? itemGenerator.apply(pl) : itemStack;
    }

    public void updateItem(LobbyPlayer<?> pl) {
        ItemUtils.updateToMatch(pl.getPlayer().getInventory().getItemInMainHand(), getItem(pl));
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
                LobbyPlayer<?> pl = GameManager.instance.loadedLobby.getPlayerManager().getPlayer(event.getPlayer());

                event.setCancelled(true);
                action.accept(pl);
            }
        }
    }

    @EventSubscription
    private void onInvMove(InventoryClickEvent ev) {
        if (ev.getAction() == InventoryAction.HOTBAR_SWAP) {
            if (matches(ev.getCurrentItem()) || matches(ev.getWhoClicked().getOpenInventory().getItem(ev.getHotbarButton())))
                ev.setCancelled(true);
        } else {
            if (matches(ev.getCurrentItem()))
                ev.setCancelled(true);
        }
    }

    private static ItemStack addNBT(ItemStack stack, String identifier) {
        return NBTUtils.setString(stack, NBT_KEY, identifier);
    }
}
