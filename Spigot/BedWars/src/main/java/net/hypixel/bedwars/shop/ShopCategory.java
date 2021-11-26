package net.hypixel.bedwars.shop;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.bedwars.shop.elements.*;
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
    POTIONS(new ItemBuilder(Material.BREWING_STAND_ITEM).setName("&aPotions").build(), INVIS_POT, SPEED_POT, JUMP_POT),
    UTILITY(new ItemBuilder(Material.TNT).setName("&aUtility").build(), GOLDEN_APPLE, FIREBALL, TNT, ENDER_PEARL, WATER_BUCKET, MAGIC_MILK),
    COMPASS(new ItemBuilder(Material.COMPASS).setName("&aCompass").build());

    private final ItemStack display;
    private final ShopElement[] elements;

    ShopCategory(ItemStack display, ShopElement... elements) {
        this.display = display;
        this.elements = elements;
    }


    private static final Map<ShopElement, ShopCategory> elementToCategoryMap = new HashMap<>();
    private static final Map<Material, ShopCategory> materialToCategoryMap;
    static {
        for (ShopCategory cat : values()) {
            for (ShopElement element : cat.elements) {
                elementToCategoryMap.put(element, cat);
            }
        }

        materialToCategoryMap = ShopElement.REGISTRY.createMultiKeyMap((name, el) -> {
            if (el instanceof StaticShopElement) {
                return new Material[]{((StaticShopElement) el).item.getType()};
            } else if (el instanceof TeamColoredShopElement) {
                return new Material[]{((TeamColoredShopElement) el).material};
            } else if (el instanceof PermanentItemElement) {
                return new Material[]{((PermanentItemElement) el).stack.getType()};
            } else if (el instanceof SwordShopElement) {
                return new Material[]{((SwordShopElement) el).type.getItem().getType()};
            } else if (el instanceof UpgradableShopElement) {
                UpgradableShopElement upEl = (UpgradableShopElement) el;
                UpgradableShopElement.Enum[] its = upEl.item.getValues();
                Material[] ret = new Material[its.length];
                for (int i = 0; i < its.length; i++) {
                    ret[i] = its[i].getItem().getType();
                }
                return ret;
            } else {
                return new Material[0];
            }
        }, (name, el) -> ShopCategory.lookup(el));
    }

    public static ShopCategory lookup(ShopElement item) {
        return elementToCategoryMap.get(item);
    }
    public static ShopCategory lookup(Material mat) {
        return materialToCategoryMap.get(mat);
    }
}
