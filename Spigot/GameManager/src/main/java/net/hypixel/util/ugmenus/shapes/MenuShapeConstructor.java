package net.hypixel.util.ugmenus.shapes;

import net.hypixel.util.ugmenus.Menu;

import java.util.function.Function;

public class MenuShapeConstructor {
    public static Function <Menu, MenuRect> rect(int minRow, int minColumn, int maxRow, int maxColumn) {
        return menu -> new MenuRect(menu, minRow, minColumn, maxRow, maxColumn);
    }
}
