package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.items.ItemBuilder;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class QuickAccessSection extends BedwarsShop.Section {
    public QuickAccessSection(BedwarsPlayer player) {
        super(new ItemBuilder(Material.NETHER_STAR).setName("&bQuick Buy").build()); // TODO name
        String data = "wool,stone_sword,null,wooden_pickaxe,null,speed_ii_potion_(45_seconds),tnt,null,oak_wood_planks,iron_boots,wooden_axe,null,invisibility_potion_(30_seconds),water_bucket,null,shears,null,null,dream_defender,fireball,golden_apple";
        if (player != null) {
            Meta stats = player.getStats("Bedwars");
            if (stats.get("favourites_2") == null) {
                stats.set("favourites_2", data);
            } else {
                data = stats.get("favourites_2");
            }
        }
        generate(data.split(","));
    }

    private void generate(String[] its) {
        for (String str : its) {
            if (str.equals("null")) {
                addItem(null);
            } else {
                addItem(ShopElement.REGISTRY.get(str));
            }
        }
    }

    public static QuickAccessSection getDefault() {
        return new QuickAccessSection(null); //TODO
    }
}
