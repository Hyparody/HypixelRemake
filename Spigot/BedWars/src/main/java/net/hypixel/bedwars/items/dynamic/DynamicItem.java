package net.hypixel.bedwars.items.dynamic;

import net.hypixel.util.registry.Registry;
import org.bukkit.inventory.ItemStack;

public interface DynamicItem<T extends DynamicItemHandler> {
    Registry<String, DynamicItem<? extends DynamicItemHandler>> REGISTRY = new Registry<>();

    DynamicItem<ItemTnt> TNT = REGISTRY.register("tnt", new DynamicItemImpl<>(new ItemTnt()));
    DynamicItem<ItemFireball> FIREBALL = REGISTRY.register("fireball", new DynamicItemImpl<>(new ItemFireball()));


    static void register() {
        //This just loads the class, therefore initializing the items
    }

    ItemStack getItem();
    T getHandler();
}
