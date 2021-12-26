package net.hypixel.skyblock.inventory.items.type;

import net.hypixel.network.util.Registry;
import org.bukkit.Material;

public class Items {
    private static final Registry<String, Item> REGISTRY = new Registry<>();
    private static Item register(Item item) {
        REGISTRY.register(item.identifier, item);
        return item;
    }

    Item CUSTOM = register(new Item("CUSTOM", null, null));

    Item STONE = register(new Item("STONE", Material.STONE, Tier.COMMON));

    public static Item lookup(String id) {
        return REGISTRY.get(id);
    }
}
