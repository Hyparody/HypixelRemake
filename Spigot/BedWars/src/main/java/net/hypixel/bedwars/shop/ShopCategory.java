package net.hypixel.bedwars.shop;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

import static net.hypixel.bedwars.shop.ShopElement.*;

@Getter
public enum ShopCategory {
    BLOCKS(new ItemBuilder(Material.HARD_CLAY).setName("&aBlocks").build(), WOOL, HARDENED_CLAY, GLASS, END_STONE, LADDERS, WOOD, OBSIDIAN),
    MELEE(new ItemBuilder(Material.GOLD_SWORD).setName("&aMelee").build(), STONE_SWORD, IRON_SWORD, DIAMOND_SWORD, KNOCKBACK_STICK),
    ARMOR(new ItemBuilder(Material.CHAINMAIL_BOOTS).setName("&aArmor").build(), CHAIN_ARMOR, IRON_ARMOR, DIAMOND_ARMOR),
    TOOLS(new ItemBuilder(Material.STONE_PICKAXE).setName("&aTools").build(), SHEARS, PICKAXE, AXE),
    RANGED(new ItemBuilder(Material.BOW).setName("&aRanged").build(), ARROW, BOW, BOW_POWER_I, BOW_POWER_I_PUNCH_I),
    POTIONS(new ItemBuilder(Material.BREWING_STAND_ITEM).setName("&aPotions").build(), INVIS_POT),
    UTILITY(new ItemBuilder(Material.TNT).setName("&aUtility").build(), GOLDEN_APPLE, FIREBALL, TNT, ENDER_PEARL, WATER_BUCKET);

    private final ItemStack display;
    private final ShopElement[] elements;

    ShopCategory(ItemStack display, ShopElement... elements) {
        this.display = display;
        this.elements = elements;
    }


    private static final Map<ShopElement, ShopCategory> elementToCategoryMap = new HashMap<>();
    static {
        for (ShopCategory cat : values()) {
            for (ShopElement element : cat.elements) {
                elementToCategoryMap.put(element, cat);
            }
        }
    }

    public static ShopCategory lookup(ShopElement item) {
        return elementToCategoryMap.get(item);
    }
}
