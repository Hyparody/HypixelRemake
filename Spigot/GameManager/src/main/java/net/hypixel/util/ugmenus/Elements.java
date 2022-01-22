package net.hypixel.util.ugmenus;

import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;

public class Elements {
    public static MenuElement filler(int color) {
        return new MenuElement(new ItemBuilder(Material.STAINED_GLASS_PANE, 1, color).setName("&7").build());
    }
}
