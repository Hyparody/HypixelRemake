package net.hypixel.bedwars.teams;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public enum TeamUpgradeType {
    PROTECTION(4, new int[]{4, 8, 12, 16}, new ItemBuilder(Material.IRON_CHESTPLATE).setName("&aProtection").build());

    private int max;
    private int[] costs;
    private ItemStack icon;
}
