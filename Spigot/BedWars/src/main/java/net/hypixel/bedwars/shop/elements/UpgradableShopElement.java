package net.hypixel.bedwars.shop.elements;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.bedwars.shop.*;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.items.InvUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;


public class UpgradableShopElement implements ShopElement {
    public final Enum item;

    public UpgradableShopElement(Enum item) {
        this.item = item;
        EventSubscriptions.instance.subscribe(this);
    }

    @Override
    public ShopItemData getData(BedwarsPlayer player) {
        Enum e = item.getLevel(player);
        int nextOrdinal = e == null ? 0 : e.ordinal() + 1;
        Enum incr = nextOrdinal < item.getMax() ? item.getValues()[nextOrdinal] : e;
        if (incr == null) {
            throw new IllegalStateException("Incr (incremented upgradable shop item enum) is null");
        }

        ShopResult res = new ShopResult(true, "", "");
        if (nextOrdinal == 0 && player.getPlayer().getInventory().firstEmpty() == -1)
            res = new ShopResult(false, "&cInventory Full!", "&cPurchase Failed! Your inventory is full!");
        if (nextOrdinal >= item.getMax())
            res = new ShopResult(false, "&aMAXED", "&cYou've already purchased this item!");

        return new ShopItemData(player, incr.getItem(),
                "This is an upgradable item.\nIt will lose 1 tier upon death!\n\nYou will permanently respawn\nwith at least the lowest tier.",
                res, incr.getCostResource(), incr.getCost(), incr.getCost(), () -> {
            Player player1 = player.getPlayer();
            if (player1 != null) {
                incr.apply(player);
            }
            incr.setLevel(player);
        });
    }

    @EventSubscription
    private void onDrop(PlayerDropItemEvent event) {
        for (int i = 0; i < item.getValues().length; i++) {
            ItemStack it = item.getValues()[i].getItem();
            if(it.isSimilar(event.getItemDrop().getItemStack()))
                event.setCancelled(true);
        }
    }

    @EventSubscription
    private void onMove2(InventoryDragEvent event) {
        for (int i = 0; i < item.getValues().length; i++) {
            ItemStack stack = item.getValues()[i].getItem();
            if (stack.isSimilar(event.getOldCursor())) {
                for (Integer rawSlot : event.getRawSlots()) {
                    if (rawSlot < event.getView().getTopInventory().getSize()) {
                        event.setCancelled(true);
                        return;
                    }
                }
            }
        }
    }

    @EventSubscription
    private void onMove(InventoryClickEvent event) {
        for (int i = 0; i < item.getValues().length; i++) {
            ItemStack stack = item.getValues()[i].getItem();
            if (stack.isSimilar(event.getCursor()) &&
                    event.getClickedInventory() != null &&
                    !event.getClickedInventory().equals(event.getWhoClicked().getInventory())) {
                event.setCancelled(true);
            }
            if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY && stack.isSimilar(event.getCurrentItem())) {
                event.setCancelled(true);
            }
            if ((event.getAction() == InventoryAction.HOTBAR_SWAP
                    || event.getAction() == InventoryAction.HOTBAR_MOVE_AND_READD) &&
                    event.getClickedInventory() != null &&
                    !event.getClickedInventory().equals(event.getWhoClicked().getInventory())) {
                ItemStack st = event.getWhoClicked().getInventory().getItem(event.getHotbarButton());
                if (st == null) return;
                if (stack.getType() == st.getType()) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventSubscription
    private void onStore(InventoryClickEvent event) {

    }

    public interface Enum {
        ItemStack getItem();

        BedwarsResource getCostResource();

        int getCost();

        int getMax();

        int ordinal();

        Enum[] getValues();

        Enum getLevel(BedwarsPlayer player);

        void setLevel(BedwarsPlayer player);

        default void apply(BedwarsPlayer player) {
            Player pl = player.getPlayer();
            int prevOrdinal = ordinal() - 1;
            ItemStack item = getItem();
            ItemStack prev = getValues()[Math.max(0, prevOrdinal)].getItem();
            if (!InvUtils.replaceType(pl, prev.getType(), item)) {
                new HotbarSettings(player).addItem(pl, item);
            }
        }
    }
}
