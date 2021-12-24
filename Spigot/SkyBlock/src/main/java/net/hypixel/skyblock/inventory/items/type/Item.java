package net.hypixel.skyblock.inventory.items.type;

import lombok.AllArgsConstructor;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;

@AllArgsConstructor
public class Item {
    public String identifier;

    public Material type;
    public Tier tier;

    public ItemBuilder render() {
        return new ItemBuilder(type)
                .addLore(tier.getDisplayName());
    }
}
