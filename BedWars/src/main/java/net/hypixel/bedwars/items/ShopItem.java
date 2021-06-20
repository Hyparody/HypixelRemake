package net.hypixel.bedwars.items;

import lombok.Getter;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.registry.Registry;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
public class ShopItem {

    public static final Registry<String, ShopItem> REGISTRY = new Registry<>();

    public static final ShopItem FIREBALL = REGISTRY.register("fireball", ShopItem.builder(new ItemBuilder(Material.FIREBALL)
            .setName("Fireball")
            .addNBT("type", "fireball")
            .build()).cost(BedwarsResource.IRON, 40).build());

    private ItemStack item; //Item given TODO possibly make this dynamic by making it Function<BedwarsPlayer, ItemStack> for use by wool
    private BedwarsResource cost; //Item taken
    private int costAmount = 0;

    public ShopItem(ItemStack stack, BedwarsResource cost, int costAmount) {
        this.item = stack;
        this.costAmount = costAmount;
        this.cost = cost;
    }


    public static ShopItemBuilder builder(ItemStack stack) {
        return new ShopItemBuilder(stack);
    }

    public static class ShopItemBuilder {

        private ItemStack item;
        private BedwarsResource cost;
        private int costAmount = 0;

        public ShopItemBuilder(ItemStack item) {
            this.item = item;
        }

        public ShopItemBuilder cost(BedwarsResource cost, int costAmount) {
            this.cost = cost;
            this.costAmount = costAmount;
            return this;
        }

        public ShopItem build() {
            return new ShopItem(item, cost, costAmount);
        }
    }
}
