package net.hypixel.bedwars.items.dynamic;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.registry.Registry;
import org.bukkit.inventory.ItemStack;

public interface DynamicItem<T extends DynamicItemHandler> {
    Registry<String, DynamicItem<? extends DynamicItemHandler>> REGISTRY = new Registry<>();

    DynamicItem<ItemTnt> TNT = REGISTRY.register("tnt", new DynamicItemImpl<>(new ItemTnt()));
    DynamicItem<ItemFireball> FIREBALL = REGISTRY.register("fireball", new DynamicItemImpl<>(new ItemFireball()));
    DynamicItem<ItemInvisPot> INVIS_POT = REGISTRY.register("invis_pot",  new DynamicItemImpl<>(new ItemInvisPot()));
    DynamicItem<ItemDreamDefender> DREAM_DEFENDER = REGISTRY.register("dream_defender", new DynamicItemImpl<>(new ItemDreamDefender()));

    static void register(Bedwars game) {
        REGISTRY.asMap().forEach((a, b) -> b.init(game));
    }

    ItemStack getItem();
    T getHandler();
    void init(Bedwars game);
}
