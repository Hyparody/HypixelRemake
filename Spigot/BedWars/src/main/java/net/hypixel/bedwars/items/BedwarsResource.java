package net.hypixel.bedwars.items;

import lombok.Getter;
import net.hypixel.util.TextUtils;
import org.bukkit.Material;

/**
 * The resources used in the Bed Wars shop
 */
public enum BedwarsResource {
    IRON(Material.IRON_INGOT, 'f', true),
    GOLD(Material.GOLD_INGOT, '6', true),
    DIAMOND(Material.DIAMOND, 'b', false),
    EMERALD(Material.EMERALD, '2', false);

    @Getter
    Material material;
    @Getter
    char colorChar;
    @Getter
    boolean plural;

    BedwarsResource(Material material, char colorChar, boolean plural) {
        this.material = material;
        this.colorChar = colorChar;
        this.plural = plural;
    }

    public String getName(int cost) {
        return cost == 1 ? getName() : getNamePlural();
    }

    public String getName() {
        return TextUtils.capitalizeFirstLetter(name().toLowerCase());
    }

    public String getNamePlural() {
        return TextUtils.capitalizeFirstLetter(name().toLowerCase() + (plural ? "" : "s"));
    }
}
