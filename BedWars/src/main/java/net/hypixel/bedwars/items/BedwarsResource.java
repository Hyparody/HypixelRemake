package net.hypixel.bedwars.items;

import lombok.Getter;
import org.bukkit.Material;

public enum BedwarsResource {
    IRON(Material.IRON_INGOT),
    GOLD(Material.GOLD_INGOT),
    DIAMOND(Material.DIAMOND),
    EMERALD(Material.EMERALD);

    @Getter
    Material material;
    BedwarsResource(Material material) {
        this.material = material;
    }
}
