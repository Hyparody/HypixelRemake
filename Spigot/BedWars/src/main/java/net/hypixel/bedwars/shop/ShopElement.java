package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.*;
import net.hypixel.bedwars.items.dynamic.DynamicItem;
import net.hypixel.bedwars.shop.elements.*;
import net.hypixel.network.util.Registry;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

public interface ShopElement {

    Registry<String, ShopElement> REGISTRY = new Registry<>();

    ShopElement FIREBALL = REGISTRY.register("fireball",
            new StaticShopElement(DynamicItem.FIREBALL.getItem(), "Right-click to launch! Great to\nknock back enemies walking on\nthin bridges.", BedwarsResource.IRON, 40, 40));

    ShopElement WOOL = REGISTRY.register("wool", new TeamColoredShopElement("Wool", null, Material.WOOL, 16,
            "Great for bridging across\nislands. Turns into your team's\ncolor.",
            BedwarsResource.IRON, 4, 4));

    ShopElement PICKAXE = REGISTRY.register("wooden_pickaxe", new UpgradableShopElement(BedwarsPickaxe.WOOD));
    ShopElement AXE = REGISTRY.register("wooden_axe", new UpgradableShopElement(BedwarsAxe.WOOD));

    ShopElement GLASS = REGISTRY.register("glass", new TeamColoredShopElement("Blast-Proof Glass", "&fBlast-Proof Glass", Material.GLASS, 4, "Immune to explosions.",
            BedwarsResource.IRON, 12, 12));

    ShopElement END_STONE = REGISTRY.register("end_stone",
            new StaticShopElement(new ItemBuilder(Material.ENDER_STONE, 12).build(), "Solid block to defend your bed.", BedwarsResource.IRON, 24, 24));

    ShopElement LADDERS = REGISTRY.register("ladders",
            new StaticShopElement(new ItemBuilder(Material.LADDER, 12).build(), "Useful to save cats stuck in\ntrees.", BedwarsResource.IRON, 4, 4));

    ShopElement HARDENED_CLAY = REGISTRY.register("hardened_clay",
            new TeamColoredShopElement("Hardened Clay", null, Material.HARD_CLAY, 16, "Basic block to defend your bed.", BedwarsResource.IRON, 12, 12));

    ShopElement OBSIDIAN = REGISTRY.register("obsidian",
            new StaticShopElement(new ItemBuilder(Material.OBSIDIAN, 4).build(), "", BedwarsResource.EMERALD, 4, 4));

    ShopElement WOOD = REGISTRY.register("oak_wood_planks",
            new StaticShopElement(new ItemBuilder(Material.WOOD, 16).build(), "", BedwarsResource.GOLD, 4, 4));

    ShopElement TNT = REGISTRY.register("tnt",
            new StaticShopElement(DynamicItem.TNT.getItem(), "&7Instantly ignites, appropriate\nto explode things!", BedwarsResource.GOLD, 4, 8));

    ShopElement KNOCKBACK_STICK = REGISTRY.register("knockback_stick",
            new StaticShopElement(new ItemBuilder(Material.STICK).addEnchantment(Enchantment.KNOCKBACK, 1).build(),
                    "&7Knockback stick", BedwarsResource.GOLD, 5, 5));

    ShopElement BOW = REGISTRY.register("bow",
            new StaticShopElement(new ItemStack(Material.BOW), "", BedwarsResource.GOLD, 12, 12));

    ShopElement BOW_POWER_I = REGISTRY.register("bow_powerI",
            new StaticShopElement(new ItemBuilder(Material.BOW).addEnchantment(Enchantment.ARROW_DAMAGE, 1).build(),
                    "", BedwarsResource.GOLD, 24, 24));

    ShopElement BOW_POWER_I_PUNCH_I = REGISTRY.register("bow_powerI_punchI",
            new StaticShopElement(new ItemBuilder(Material.BOW).addEnchantment(Enchantment.ARROW_DAMAGE, 1)
                    .addEnchantment(Enchantment.ARROW_KNOCKBACK, 1).build(),
                    "", BedwarsResource.EMERALD, 6, 6));

    ShopElement ARROW = REGISTRY.register("arrow",
            new StaticShopElement(new ItemStack(Material.ARROW, 8), "Ammo.", BedwarsResource.GOLD, 2, 2));

    ShopElement GOLDEN_APPLE = REGISTRY.register("golden_apple",
            new StaticShopElement(new ItemStack(Material.GOLDEN_APPLE), "Well-rounded healing.", BedwarsResource.GOLD, 3, 3));

    ShopElement ENDER_PEARL = REGISTRY.register("ender_pearl",
            new StaticShopElement(new ItemStack(Material.ENDER_PEARL), "The quickest way to invade enemy bases.", BedwarsResource.EMERALD, 4, 4));

    ShopElement WATER_BUCKET = REGISTRY.register("water_bucket",
            new StaticShopElement(new ItemStack(Material.WATER_BUCKET),
                    "Great to slow down approaching\nenemies. Can also protect\nagainst TNT.", BedwarsResource.GOLD, 6, 6));

    ShopElement INVIS_POT = REGISTRY.register("invisibility_potion_(30_seconds)",
            new StaticShopElement(DynamicItem.INVIS_POT.getItem(), "&9Complete Invisibility (0:30).", BedwarsResource.EMERALD, 2, 2));

    ShopElement SPEED_POT = REGISTRY.register("speed_ii_potion_(45_seconds)",
            new StaticShopElement(new ItemBuilder(Material.POTION)
                    .setName("Speed II Potion (45 seconds)")
                    .setBasePotionEffect(new PotionData(PotionType.SPEED))
                    .addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45 * 20, 1))
                    .build(), "&9Speed II (0:45).", BedwarsResource.EMERALD, 1, 1));

    ShopElement JUMP_POT = REGISTRY.register("jump_v_potion(45_seconds)",
            new StaticShopElement(new ItemBuilder(Material.POTION)
                    .setName("Jump V Potion (45 seconds)")
                    .setBasePotionEffect(new PotionData(PotionType.JUMP))
                    .addPotionEffect(new PotionEffect(PotionEffectType.JUMP, 45 * 20, 4))
                    .build(), "&9Jump Boost V (0:45).", BedwarsResource.EMERALD, 1, 1));

    ShopElement MAGIC_MILK = REGISTRY.register("magic_milk",
            new StaticShopElement(new ItemBuilder(Material.MILK_BUCKET).build(), "Avoids trigger traps for 30\nseconds after consuming.", BedwarsResource.GOLD, 4, 4));

    ShopElement SHEARS = REGISTRY.register("shears",
            new PermanentItemElement(new ItemBuilder(Material.SHEARS).setUnbreakable(true).build(), "Great to get rid of wool. You\nwill always respawn with these\nshears.",
                    BedwarsResource.IRON, 20, 20, (p) -> {
                new HotbarSettings(p).addItem(p.getPlayer(), new ItemBuilder(Material.SHEARS).setUnbreakable(true).build());
                p.boughtShears = true;
            }, (p) -> new ShopResult(!p.getPlayer().getInventory().contains(Material.SHEARS), "&aUNLOCKED", "&cYou've already purchased this item!")));

    ShopElement STONE_SWORD = REGISTRY.register("stone_sword", new SwordShopElement(BedwarsSword.STONE));

    ShopElement IRON_SWORD = REGISTRY.register("iron_sword", new SwordShopElement(BedwarsSword.IRON));

    ShopElement DIAMOND_SWORD = REGISTRY.register("diamond_sword", new SwordShopElement(BedwarsSword.DIAMOND));

    ShopElement CHAIN_ARMOR = REGISTRY.register("chain_boots", new ArmorShopElement(BedwarsArmor.CHAIN));
    ShopElement IRON_ARMOR = REGISTRY.register("iron_boots", new ArmorShopElement(BedwarsArmor.IRON));
    ShopElement DIAMOND_ARMOR = REGISTRY.register("diamond_boots", new ArmorShopElement(BedwarsArmor.DIAMOND));

    ShopElement DREAM_DEFENDER = REGISTRY.register("dream_defender", new StaticShopElement(
            DynamicItem.DREAM_DEFENDER.getItem(), "Iron Golem to help defend your\nbase. Lasts 4 minutes.", BedwarsResource.IRON, 120, 120));

    ShopItemData getData(BedwarsPlayer player);
}
