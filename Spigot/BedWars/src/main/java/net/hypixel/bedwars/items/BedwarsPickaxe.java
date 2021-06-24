package net.hypixel.bedwars.items;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.shop.UpgradableShopElement;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor
public enum BedwarsPickaxe implements UpgradableShopElement.Enum {
    WOOD(new ItemBuilder(Material.WOOD_PICKAXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 1).setUnbreakable(true).build(),
            BedwarsResource.IRON, 10),
    STONE(new ItemBuilder(Material.STONE_PICKAXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 1).setUnbreakable(true).build(),
            BedwarsResource.IRON, 10),
    GOLD(new ItemBuilder(Material.GOLD_PICKAXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 1).setUnbreakable(true).build(),
            BedwarsResource.GOLD, 3),
    DIAMOND(new ItemBuilder(Material.DIAMOND_PICKAXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 3).setUnbreakable(true).build(),
            BedwarsResource.GOLD, 6);


    private final String name;
    private final ItemStack item;
    private final BedwarsResource costResource;
    private final int cost;

    @Override
    public BedwarsResource getCostResource() {
        return costResource;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ItemStack getItem() {
        return item;
    }

    @Override
    public int getCost() {
        return cost;
    }

    @Override
    public int getMax() {
        return values().length;
    }

    @Override
    public UpgradableShopElement.Enum[] getValues() {
        return values();
    }

    @Override
    public UpgradableShopElement.Enum getLevel(BedwarsPlayer player) {
        return player.pickaxe;
    }

    @Override
    public void setLevel(BedwarsPlayer player) {
        player.pickaxe = this;
    }
}
