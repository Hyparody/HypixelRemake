package net.hypixel.bedwars.shop;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import static net.hypixel.bedwars.shop.ShopElement.*;

@Getter
@AllArgsConstructor
public enum ShopCategory {
    BLOCKS(new ItemBuilder(Material.HARD_CLAY).setName("&aBlocks").build(), new ShopElement[]{WOOL, HARDENED_CLAY, GLASS, END_STONE, LADDERS, WOOD, OBSIDIAN}),
    MELEE(new ItemBuilder(Material.GOLD_SWORD).setName("&aMelee").build(), new ShopElement[]{STONE_SWORD, IRON_SWORD, DIAMOND_SWORD, KNOCKBACK_STICK}),
    ARMOR(new ItemBuilder(Material.CHAINMAIL_BOOTS).setName("&aArmor").build(), new ShopElement[]{CHAIN_ARMOR, IRON_ARMOR, DIAMOND_ARMOR}),
    TOOLS(new ItemBuilder(Material.STONE_PICKAXE).setName("&aTools").build(), new ShopElement[]{SHEARS, PICKAXE, AXE}),
    RANGED(new ItemBuilder(Material.BOW).setName("&aRanged").build(), new ShopElement[]{ARROW, BOW, BOW_POWER_I, BOW_POWER_I_PUNCH_I}),
    POTIONS(new ItemBuilder(Material.BREWING_STAND_ITEM).setName("&aPotions").build(), new ShopElement[]{INVIS_POT}),
    UTILITY(new ItemBuilder(Material.TNT).setName("&aUtility").build(), new ShopElement[]{GOLDEN_APPLE, FIREBALL, TNT, ENDER_PEARL, WATER_BUCKET});

    private final ItemStack display;
    private final ShopElement[] elements;
}
