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
        generate(player.getFavorites());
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
