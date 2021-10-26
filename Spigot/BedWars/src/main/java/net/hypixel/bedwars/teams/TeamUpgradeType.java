package net.hypixel.bedwars.teams;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.generator.AbstractGenerator;
import net.hypixel.bedwars.generator.TeamGenerator;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.util.items.InvUtils;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

@AllArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public enum TeamUpgradeType {
    SHARPNESS(1, new int[]{4}, new ItemBuilder(Material.IRON_SWORD).setName("Sharpened Swords").addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(),
            "Your team permanently gains\nSharpness I on all swords and axes!",
            (team, lvl) -> {
                team.getPlayers().stream().filter(BedwarsPlayer::isOnline).forEach(p ->
                        InvUtils.enchantPossible(p.getPlayer(), Enchantment.DAMAGE_ALL, lvl));
            }),

    PROTECTION(4, new int[]{4, 8, 12, 16}, new ItemBuilder(Material.IRON_CHESTPLATE).setName("Hardened Armor").addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(),
            "Your team permanently gains\nProtection on all armor pieces!",
            (team, lvl) -> {
                team.getPlayers().stream().filter(BedwarsPlayer::isOnline).forEach(p ->
                        InvUtils.enchantPossible(p.getPlayer(), Enchantment.PROTECTION_ENVIRONMENTAL, lvl));
            }),

    HASTE(2, new int[]{4, 8}, new ItemBuilder(Material.GOLD_PICKAXE).setName("Maniac Miner").addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(),
            "All players on your team\npermanently gain Haste.",
            (team, lvl) -> {
                team.getPlayers().stream().filter(BedwarsPlayer::isOnline).forEach(p -> {
                    p.getPlayer().removePotionEffect(PotionEffectType.FAST_DIGGING);
                    p.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, 20 * 3, lvl - 1, false, false));
                });
            }),

    FORGE(4, new int[]{4, 8, 12, 16}, new ItemBuilder(Material.IRON_PICKAXE).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(),
            "Upgrade resource spawning on\nyour island.",
            (team, lvl) -> {
                if (lvl >= 3) {

                    //Get team generator
                    List<AbstractGenerator<?>> gens = new ArrayList<>(team.getGame().getGeneratorManager().getGenerators());
                    gens.removeIf(g -> !(g instanceof TeamGenerator) || ((TeamGenerator) g).getData().getTeam() != team.getTeamColor());
                    TeamGenerator generator = (TeamGenerator) gens.get(0);

                    //Check for emerald generator
                    List<BedwarsMapData.GeneratorData> genData = generator.getData().getSubGens();
                    for (BedwarsMapData.GeneratorData genDatum : genData) {
                        if (genDatum.getType() == BedwarsMapData.GeneratorType.EMERALD) {
                            return;
                        }
                    }

                    //No emerald generator
                    //Add it
                    BedwarsMapData.GeneratorData generatorData = new BedwarsMapData.GeneratorData(BedwarsMapData.GeneratorType.EMERALD, 65 * 20);
                    generator.getData().getSubGens().add(generatorData);
                }
            },
            new String[]{"+50% Resources", "+100% Resources", "Spawn emeralds", "+200% Resources"},
            new String[]{"Iron Forge", "Iron Forge", "Iron Forge", "Iron Forge"}),
    HEAL_POOL(1, new int[]{1}, new ItemBuilder(Material.BEACON).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(),
            "Creates a Regeneration field\naround your base!",
            (team, lvl) -> {
            }
    ),
    DRAGON_BUFF(1, new int[]{5}, new ItemBuilder(Material.DRAGON_EGG).addItemFlags(ItemFlag.HIDE_ATTRIBUTES).build(),
            "Your team will have 2 dragons\ninstead of 1 during deathmatch!",
            (team, lvl) -> {
            }
    );


    private int max;
    private int[] costs;
    private ItemStack icon;
    private String description;
    private BiConsumer<BedwarsTeam, Integer> applier;
    private String[] costStrings = null;
    private String[] nameStrings = null;

    TeamUpgradeType(int max, int[] costs, ItemStack icon, String description, BiConsumer<BedwarsTeam, Integer> applier) {
        this.max = max;
        this.costs = costs;
        this.icon = icon;
        this.description = description;
        this.applier = applier;
    }


}
