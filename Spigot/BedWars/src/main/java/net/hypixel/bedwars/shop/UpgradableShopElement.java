package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.util.items.InvUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;


public class UpgradableShopElement implements ShopElement {
    private Enum item;

    public UpgradableShopElement(Enum item) {
        this.item = item;
    }

    @Override
    public ShopItemData getData(BedwarsPlayer player) {
        Enum e = item.getLevel(player);
        int nextOrdinal = e == null ? 0 : e.ordinal() + 1;
        Enum incr = nextOrdinal < item.getMax() ? item.getValues()[nextOrdinal] : e;
        if(incr == null) {
            throw new IllegalStateException("Incr (incremented upgradable shop item enum) is null");
        }

        return new ShopItemData(player, incr.getItem(),
                "This is an upgradable item.\nIt will lose 1 tier upon death!\n\nYou will permanently respawn\nwith at least the lowest tier.", new ShopResult(nextOrdinal < item.getMax(),
                "&aMAXED", "&cYou've already purchased this item!"), incr.getCostResource(), incr.getCost(), () -> {
            Player player1 = player.getPlayer();
            if (player1 != null) {
                incr.apply(player);
            }
            incr.setLevel(player);
        });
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
            int prevOrdinal = ordinal() - 1;
            ItemStack prev = getValues()[Math.max(0, prevOrdinal)].getItem();
            if(!InvUtils.replace(player.getPlayer(), prev, getItem())) {
                player.getPlayer().getInventory().addItem(getItem());
            }
        }
    }
}
