package net.hypixel.bedwars.items;

import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class PlayerArmor {
    public static ItemStack[] createArmor(TeamColor color) {
        return new ItemStack[]{
                new ItemBuilder(Material.LEATHER_BOOTS)
                        .setName("Boots")
                        .setLeatherColour(color.getArmorColor())
                        .setUnbreakable(true)
                        .build(),
                new ItemBuilder(Material.LEATHER_LEGGINGS)
                        .setName("Leggings")
                        .setLeatherColour(color.getArmorColor())
                        .setUnbreakable(true)
                        .build(),
                new ItemBuilder(Material.LEATHER_CHESTPLATE)
                        .setName("Chestplate")
                        .setLeatherColour(color.getArmorColor())
                        .setUnbreakable(true)
                        .build(),
                new ItemBuilder(Material.LEATHER_HELMET)
                        .setName("Helmet")
                        .setLeatherColour(color.getArmorColor())
                        .setUnbreakable(true)
                        .build()
        };
    }
}
