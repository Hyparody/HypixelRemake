package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsPickaxe;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.util.collections.Quadruplet;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.registry.Registry;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public interface ShopItem {

    Registry<String, ShopItem> REGISTRY = new Registry<>();

    ShopItem FIREBALL = REGISTRY.register("fireball",
            (player) -> new Quadruplet<>(new ItemBuilder(Material.FIREBALL).setName("Fireball").addNBT("type", "fireball").build(), BedwarsResource.IRON, 40, null));

    ShopItem WOOL = REGISTRY.register("wool",
            (player) -> new Quadruplet<>(new ItemBuilder(Material.WOOL, 16, player.getTeam().getTeamColor().getDyeColor().getWoolData())
                    .setName("&" + player.getTeam().getTeamColor().getColorChar() + "Wool").build(),
                    BedwarsResource.IRON, 4, null));

    ShopItem PICKAXE = REGISTRY.register("pickaxe",
            (player) -> {
                BedwarsPickaxe pickaxe = BedwarsPickaxe.values()[Math.min(BedwarsPickaxe.values().length - 1, player.getPickaxe().ordinal() + 1)];
                return new Quadruplet<>(pickaxe.getItem(),
                        BedwarsResource.IRON, 12, () -> player.setPickaxe(pickaxe));
            });

    ShopItem GLASS = REGISTRY.register("glass",
            (player) -> new Quadruplet<>(new ItemBuilder(Material.STAINED_GLASS, 4, player.getTeam().getTeamColor().getDyeColor().getWoolData())
                    .setName("&" + player.getTeam().getTeamColor().getColorChar() + "Blast-proof Glass").build(),
                    BedwarsResource.IRON, 4, null));

    ShopItem END_STONE = REGISTRY.register("end_stone",
            (player) -> new Quadruplet<>(new ItemBuilder(Material.ENDER_STONE, 8).build(), BedwarsResource.IRON, 12, null));

    ShopItem OBSIDIAN = REGISTRY.register("obsidian",
            (player) -> new Quadruplet<>(new ItemBuilder(Material.OBSIDIAN).build(), BedwarsResource.EMERALD, 4, null));

    ShopItem WOOD = REGISTRY.register("wood", //TODO I'm 100% sure this is not the right cost
            (player) -> new Quadruplet<>(new ItemBuilder(Material.WOOD, 8).build(), BedwarsResource.IRON, 12, null));

    Quadruplet<ItemStack, BedwarsResource, Integer, Runnable> get(BedwarsPlayer player);
}
