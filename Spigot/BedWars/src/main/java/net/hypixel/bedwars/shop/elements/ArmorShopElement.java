package net.hypixel.bedwars.shop.elements;

import net.hypixel.bedwars.items.BedwarsArmor;
import net.hypixel.bedwars.shop.ShopResult;
import net.hypixel.util.items.ItemBuilder;

/**
 * A type of shop element specifically for armor (handles upgrading)
 */
public class ArmorShopElement extends PermanentItemElement {
    /**
     * Create an ArmorShopElement for a specific
     * tier of armor
     *
     * @param armor Tier of armor
     */
    public ArmorShopElement(BedwarsArmor armor) {
        super(new ItemBuilder(armor.getBoots()).build(), "", armor.getRes(), armor.getCost(), armor.getCost(), p -> p.setArmor(armor), p -> {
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
