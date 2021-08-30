package net.hypixel.util.ugmenus;

import org.bukkit.entity.HumanEntity;

import java.util.List;

public abstract class PagedMenu extends Menu {
    public PagedMenu(String title, int rows) {
        super(title, rows);
    }

    public abstract List<MenuElement> getElements(HumanEntity player);

    @Override
    public void setup(HumanEntity player) {

    }
}
