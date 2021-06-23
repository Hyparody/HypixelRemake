package net.hypixel.bedwars.items.dynamic;

import net.hypixel.bedwars.Bedwars;
import org.bukkit.inventory.ItemStack;

public class DynamicItemImpl<T extends DynamicItemHandler> implements DynamicItem<T> {

    private T handler;

    public DynamicItemImpl(T handler) {
        this.handler = handler;
    }

    @Override
    public ItemStack getItem() {
        return handler.getItem();
    }

    @Override
    public T getHandler() {
        return handler;
    }

    @Override
    public void init(Bedwars game) {
        handler.game = game;
    }
}
