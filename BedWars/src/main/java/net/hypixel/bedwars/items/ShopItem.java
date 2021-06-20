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
            .build()).cost(new ItemBuilder(Material.IRON_INGOT).setAmount(40).build()).build());

    private ItemStack item; //Item given TODO possibly make this dynamic by making it Function<BedwarsPlayer, ItemStack> for use by wool
    private ItemStack cost; //Item taken

    public ShopItem(ItemStack stack, ItemStack cost) {
        this.item = stack;
        this.cost = cost;
    }


    public static ShopItemBuilder builder(ItemStack stack) {
        return new ShopItemBuilder(stack);
    }

    public static class ShopItemBuilder {

        private ItemStack item;
        private ItemStack cost;

        public ShopItemBuilder(ItemStack item) {
            this.item = item;
        }

        public ShopItemBuilder cost(ItemStack cost) {
            this.cost = cost;
            return this;
        }

        public ShopItem build() {
            return new ShopItem(item, cost);
        }
    }
}
