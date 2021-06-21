package net.hypixel.bedwars.shop;

import lombok.AllArgsConstructor;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.gamemanager.game.Result;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor
public class UpgradableShopElement implements ShopElement{
    private Enum item;

    @Override
    public ShopItemData getData(BedwarsPlayer player) {
        Enum e = item.getLevel(player);

        return new ShopItemData(player, e.ordinal()+1 < e.getMax() ? e.values()[e.ordinal()+1].getItem() : e.getItem(),
                "TODO", new Result(e.ordinal()+1 < e.getMax(),
                "&cMax level reached!"), e.getCostResource(), e.getCost(), () -> {
            Player player1 = Bukkit.getPlayer(player.getId());
            if(player1 != null) {
                player1.getInventory().remove(e.getItem());
            }
        });
    }

    public interface Enum {
        ItemStack getItem();
        BedwarsResource getCostResource();
        int getCost();
        int getMax();
        int ordinal();
        Enum[] values();
        default Enum getLevel(BedwarsPlayer player) {
            {
                Player player1 = Bukkit.getPlayer(player.getId());
                if(player1 == null)
                    return null;

                UpgradableShopElement.Enum e = null;
                for (int i = 0; i < values().length; i++) {
                    ItemStack stack = values()[i].getItem();
                    if(stack != null) {
                        if(!player1.getInventory().containsAtLeast(stack, 1))
                            break;
                    }
                    e = values()[i];
                }
                return e;
            }
        }
    }
}
