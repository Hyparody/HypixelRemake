package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.bedwars.teams.TeamUpgradeType;
import net.hypixel.util.TextUtils;
import net.hypixel.util.items.InvUtils;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.math.NumberUtils;
import net.hypixel.util.ugmenus.Menu;
import net.hypixel.util.ugmenus.MenuElement;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MenuTeamShop extends Menu {
    private final BedwarsTeamShop shop;

    public MenuTeamShop(BedwarsTeamShop shop) {
        super("Team Upgrades", 5);
        this.shop = shop;
    }

    @Override
    public void setup(HumanEntity player) {

        BedwarsPlayer bedwarsPlayer = shop.getTeam().getGame().getPlayerManager().getPlayer(player);

        List<MenuElement> elementList = new ArrayList<>();

        int diamonds = InvUtils.count(bedwarsPlayer.getPlayer(), new ItemStack(BedwarsResource.DIAMOND.getMaterial()))[0];

        for (TeamUpgradeType value : TeamUpgradeType.values()) {
            int level = shop.getTeam().getTeamUpgrades().get(value);

            int cost = value.getCosts()[Math.min(value.getMax() - 1, level)];

            String[] costStrings = new String[value.getMax()];
            if (value.getMax() > 1) {
                for (int i = 0; i < value.getMax(); i++) {
                    String p = TextUtils.capitalizeFirstLetter(value.name()) + " " + NumberUtils.toRoman(i + 1);
                    if (value.getCostStrings() != null)
                        p = value.getCostStrings()[i];
                    costStrings[i] = (level > i ? "&a" : "&7") + "Tier " + (i + 1) + ": " +
                            p + ", &b" +
                            value.getCosts()[i] + " Diamonds";
                }
            } else if (value.getMax() == 1) {
                costStrings[0] = "&7Cost: &b" + cost + " Diamonds";
            }

            ItemBuilder icon = new ItemBuilder(value.getIcon());
            if (value.getNameStrings() != null) {
                icon.setName(value.getNameStrings()[Math.min(value.getMax() - 1, level)]);
            }

            elementList.add(new MenuElement(new ItemBuilder(value.getIcon())
                    .setName((diamonds >= cost ? "&a" : "&c") + icon.getName() +
                            (value.getMax() <= 1 ? "" : " " + NumberUtils.toRoman(Math.min(value.getMax(), level + 1))))
                    .addLore(MenuShop.addToAllIn("&7", value.getDescription().split("\n")))
                    .addLore("")
                    .addLore(costStrings)
                    .addLore("", level >= value.getMax() ? "&aMAXED" : (diamonds >= cost ? "&eClick to purchase!" : "&cYou don't have enough Diamonds!"))
                    .build())
                    .leftClick((e) -> {
                        int currentLevel = shop.getTeam().getTeamUpgrades().get(value); //Get current level, as it may have changed

                        if (currentLevel >= value.getMax()) {
                            setup(e.getWhoClicked());
                            ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_ENDERMEN_TELEPORT, 1f, 0.8f);
                            bedwarsPlayer.sendMessage("&cYou have already reached the max level!");
                            return;
                        }

                        int missing;
                        if ((missing = MenuShop.removeFromInventory(e.getWhoClicked().getInventory(), new ItemStack(Material.DIAMOND),
                                value.getCosts()[currentLevel])) != 0) {
                            setup(e.getWhoClicked());
                            ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_ENDERMEN_TELEPORT, 1f, 0.8f);
                            bedwarsPlayer.sendMessage("&cYou don't have enough Diamonds! Need " + missing + " more!");
                            return;
                        }
                        ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.BLOCK_NOTE_PLING, 1f, 2.0f);
                        shop.getTeam().getTeamUpgrades().put(value, level + 1);

                        shop.getTeam().getPlayers().forEach(p -> {
                            UUID id = p.getId();
                            Player player1 = Bukkit.getPlayer(id);
                            if (player1 != null) {
                                player1.playSound(player1.getLocation(), Sound.BLOCK_NOTE_PLING, 1f, 2.0f);
                                player1.sendMessage(ChatColor.GREEN + e.getWhoClicked().getName() + " purchased " +
                                        ChatColor.GOLD + TextUtils.capitalizeFirstLetter(value.name()) + " " + NumberUtils.toRoman(level + 1));
                            }
                        });
                        open(e.getWhoClicked());
                    }));
        }

        evenlyDistribute(1, elementList.toArray(new MenuElement[0]));
    }
}
