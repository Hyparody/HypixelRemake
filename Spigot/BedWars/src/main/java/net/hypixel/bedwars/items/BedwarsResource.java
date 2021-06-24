package net.hypixel.bedwars.items;

import lombok.Getter;
import net.hypixel.util.TextUtils;
import org.bukkit.Material;

public enum BedwarsResource {
    IRON(Material.IRON_INGOT, 'f'),
    GOLD(Material.GOLD_INGOT, '6'),
    DIAMOND(Material.DIAMOND, 'b'),
    EMERALD(Material.EMERALD, 'a');

    @Getter
    Material material;
    @Getter
    char colorChar;
    BedwarsResource(Material material, char colorChar) {
        this.material = material;
        this.colorChar = colorChar;
    }

    public String getName() {
        return TextUtils.capitalizeFirstLetter(name().toLowerCase());
    }
}
