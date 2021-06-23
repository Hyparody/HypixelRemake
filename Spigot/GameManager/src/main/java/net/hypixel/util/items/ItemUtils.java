package net.hypixel.util.items;

import org.bukkit.Material;

public class ItemUtils {

    public static Material getStained(Material material) {
        switch(material) {
            case GLASS:
                return Material.STAINED_GLASS;
            case HARD_CLAY:
                return Material.STAINED_CLAY;
            case THIN_GLASS:
                return Material.STAINED_GLASS_PANE;
            default:
                return material;
        }
    }
}
