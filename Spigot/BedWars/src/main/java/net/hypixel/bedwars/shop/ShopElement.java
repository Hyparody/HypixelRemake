package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsAxe;
import net.hypixel.bedwars.items.BedwarsPickaxe;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.bedwars.items.dynamic.DynamicItem;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.registry.Registry;
import org.bukkit.Material;

public interface ShopElement {

    Registry<String, ShopElement> REGISTRY = new Registry<>();

    ShopElement FIREBALL = REGISTRY.register("fireball",
            new StaticShopElement(DynamicItem.FIREBALL.getItem(), "", BedwarsResource.IRON, 40));

    ShopElement WOOL = REGISTRY.register("wool",new TeamColoredShopElement(Material.WOOL, 16, "TODO",
            BedwarsResource.IRON, 4));

    ShopElement PICKAXE = REGISTRY.register("pickaxe", new UpgradableShopElement(BedwarsPickaxe.WOOD));
    ShopElement AXE = REGISTRY.register("axe", new UpgradableShopElement(BedwarsAxe.WOOD));

    ShopElement GLASS = REGISTRY.register("glass", new TeamColoredShopElement(Material.STAINED_GLASS, 4, "TODO",
            BedwarsResource.IRON, 12));

    ShopElement END_STONE = REGISTRY.register("end_stone",
            new StaticShopElement(new ItemBuilder(Material.ENDER_STONE, 8).build(), "", BedwarsResource.IRON, 12));

    ShopElement OBSIDIAN = REGISTRY.register("obsidian",
            new StaticShopElement(new ItemBuilder(Material.OBSIDIAN, 4).build(), "", BedwarsResource.EMERALD, 4));

    ShopElement WOOD = REGISTRY.register("wood",
            new StaticShopElement(new ItemBuilder(Material.WOOD, 16).build(), "", BedwarsResource.GOLD, 4));

    ShopElement TNT = REGISTRY.register("tnt",
            new StaticShopElement(DynamicItem.TNT.getItem(), "&7Blows things up?", BedwarsResource.GOLD, 8));

    ShopItemData getData(BedwarsPlayer player);
}
