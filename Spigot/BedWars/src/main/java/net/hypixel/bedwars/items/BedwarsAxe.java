package net.hypixel.bedwars.items;

import lombok.AllArgsConstructor;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.shop.UpgradableShopElement;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor
public enum BedwarsAxe implements UpgradableShopElement.Enum {
    WOOD(new ItemBuilder(Material.WOOD_AXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 1).setUnbreakable(true).build(),
            BedwarsResource.IRON, 10),
    STONE(new ItemBuilder(Material.STONE_AXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 1).setUnbreakable(true).build(),
            BedwarsResource.IRON, 10),
    IRON(new ItemBuilder(Material.IRON_AXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 1).setUnbreakable(true).build(),
            BedwarsResource.GOLD, 3),
    DIAMOND(new ItemBuilder(Material.DIAMOND_AXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).addEnchantment(Enchantment.DIG_SPEED, 1).setUnbreakable(true).build(),
            BedwarsResource.GOLD, 6);

    private String name;
    private final ItemStack item;
    private final BedwarsResource costResource;
    private final int cost;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ItemStack getItem() {
        return item;
    }

    @Override
    public BedwarsResource getCostResource() {
        return costResource;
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
        return player.axe;
    }

    @Override
    public void setLevel(BedwarsPlayer player) {
        player.axe = this;
    }
}
