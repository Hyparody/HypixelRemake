package net.hypixel.skyblock.inventory.containers;

import net.hypixel.util.ugmenus.Menu;

public class MenuContainer extends Container {
    private Menu menu;

    public MenuContainer(Menu menu) {
        super(menu.getRows() * 9);
    }
}
