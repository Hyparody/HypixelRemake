package net.hypixel.bedwars.items;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.teams.TeamUpgradeType;
import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

public class PlayerArmor {
    public static ItemStack[] createArmor(BedwarsPlayer player) {
        int prot = player.getTeam().getTeamUpgrades().getOrDefault(TeamUpgradeType.PROTECTION, 0);
        return new ItemStack[]{
                new ItemBuilder(player.getArmor().getBoots())
                        .addEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, prot)
                        .setLeatherColour(player.getTeam().getTeamColor().getArmorColor())
                        .setUnbreakable(true)
                        .build(),
                new ItemBuilder(player.getArmor().getLeggings())
                        .addEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, prot)
                        .setLeatherColour(player.getTeam().getTeamColor().getArmorColor())
                        .setUnbreakable(true)
                        .build(),
                new ItemBuilder(Material.LEATHER_CHESTPLATE)
                        .addEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, prot)
                        .setLeatherColour(player.getTeam().getTeamColor().getArmorColor())
                        .setUnbreakable(true)
                        .build(),
                new ItemBuilder(Material.LEATHER_HELMET)
                        .addEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, prot)
                        .setLeatherColour(player.getTeam().getTeamColor().getArmorColor())
                        .setUnbreakable(true)
                        .addEnchantment(Enchantment.WATER_WORKER, 1)
                        .build()
        };
    }
}
