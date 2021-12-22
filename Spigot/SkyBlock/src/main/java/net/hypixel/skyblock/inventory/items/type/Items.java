package net.hypixel.skyblock.inventory.items.type;

import net.hypixel.network.util.Registry;
import org.bukkit.Material;

public class Items {
    private static final Registry<String, Item> REGISTRY = new Registry<>();
    private static void register(Item item) {
        REGISTRY.register(item.identifier, item);
    }

    public static final Item STONE = new Item("STONE", Material.STONE, Tier.COMMON);

    public static Item lookup(String id) {
        return REGISTRY.get(id);
    }
}
