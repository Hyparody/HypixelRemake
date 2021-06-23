package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.gamemanager.game.Result;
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

        return new ShopItemData(player, nextOrdinal < item.getMax() ? incr.getItem() : e == null ? null : e.getItem(),
                "TODO", new Result(nextOrdinal < item.getMax(),
                "&cMax level reached!"), incr.getCostResource(), incr.getCost(), () -> {
            Player player1 = player.getPlayer();
            if (player1 != null && e != null) {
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
            player.getPlayer().getInventory().remove(prev);
            player.getPlayer().getInventory().addItem(getItem());
        }
    }
}
