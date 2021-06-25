package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsArmor;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;
import java.util.function.Function;

public class ArmorShopElement extends PermanentItemElement {
    public ArmorShopElement(BedwarsArmor armor) {
        super(new ItemBuilder(armor.getBoots()).build(), "", armor.getRes(), armor.getCost(), p -> p.setArmor(armor), p -> {
            if (p.getArmor() == armor) {
                return new ShopResult(false, "&aUNLOCKED", "&cYou've already purchased this item!");
            }
            if (p.getArmor().ordinal() > armor.ordinal()) {
                return new ShopResult(false, "&cHigher tier unlocked", "&cYou already have a higher tier of this item!");
            }
            return new ShopResult(true, "", "");
        });
    }
}
