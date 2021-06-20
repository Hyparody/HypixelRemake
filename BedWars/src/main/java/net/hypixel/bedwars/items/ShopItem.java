package net.hypixel.bedwars.items;

import lombok.Getter;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.collections.Triplet;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.registry.Registry;
import org.apache.commons.lang3.tuple.Triple;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.function.Function;

public interface ShopItem {

    Registry<String, ShopItem> REGISTRY = new Registry<>();

    ShopItem FIREBALL = REGISTRY.register("fireball",
            (player) -> new Triplet<>(new ItemBuilder(Material.FIREBALL).setName("Fireball").addNBT("type", "fireball").build(), BedwarsResource.IRON, 40));


    Triplet<ItemStack, BedwarsResource, Integer> get(BedwarsPlayer player);
}
