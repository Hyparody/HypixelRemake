package net.hypixel.bedwars.shop;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.bedwars.BedwarsMode;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.util.items.ItemUtils;
import net.hypixel.util.math.NumberUtils;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
@Getter
public class ShopItemData {
    private final BedwarsPlayer player;
    private final ItemStack item;
    private final String description;
    private final ShopResult buyable;
    private final BedwarsResource resource;
    private final int eightTeamsCost;
    private final int fourTeamsCost;
    private final Runnable buyCallback;

    public String getName() {
        String nmsName = CraftItemStack.asNMSCopy(item).getName();
        List<String> ecs = new ArrayList<>();
        for (Map.Entry<Enchantment, Integer> ent : item.getEnchantments().entrySet()) {
            ecs.add(ItemUtils.getNiceName(ent.getKey()) + " " + NumberUtils.toRoman(ent.getValue()));
        }
        if (ecs.isEmpty()) return nmsName;
        return nmsName + " (" + String.join(", ", ecs) + ")";
    }

    public int getCost(BedwarsMode mode) {
        return switch (mode) {
            case BEDWARS_EIGHT_ONE, BEDWARS_EIGHT_TWO -> eightTeamsCost;
            case BEDWARS_FOUR_THREE, BEDWARS_FOUR_FOUR, BEDWARS_TWO_FOUR -> fourTeamsCost;
        };
    }
}
