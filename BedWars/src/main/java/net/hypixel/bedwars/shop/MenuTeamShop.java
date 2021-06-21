package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.teams.TeamUpgradeType;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.menus.Menu;
import net.hypixel.util.menus.MenuElement;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MenuTeamShop extends Menu {

    private Bedwars game;
    private BedwarsTeamShop shop;

    public MenuTeamShop(Bedwars game, BedwarsTeamShop shop) {
        this.setSize(3);
        this.setTitle("Team Upgrades");
        this.game = game;
        this.shop = shop;
    }

    @Override
    public void build(UUID player) {

        List<MenuElement> elementList = new ArrayList<>();
        for (TeamUpgradeType value : TeamUpgradeType.values()) {
            int level = shop.getTeam().getTeamUpgrades().get(value);
            elementList.add(new MenuElement(new ItemBuilder(value.getIcon()).addLore("",
                    level == value.getMax() ? "&cMax level reached!" : "&b" + value.getCosts()[level] + " Diamonds").build())
                    .clickBuilder().onLeftClick((e) -> {
                        int currentLevel = shop.getTeam().getTeamUpgrades().get(value); //Get current level, as it may have changed
                        if(!MenuShop.removeFromInventory(e.getWhoClicked().getInventory(), new ItemStack(Material.DIAMOND), value.getCosts()[currentLevel])) {
                            build(player);
                            getElement(e.getSlot()).addTempLore(this, "&cYou don't have enough diamonds!", 60);
                            ((Player)e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_ITEM_BREAK, 0.5f, 0.8f);
                            return;
                        }
                        ((Player)e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.BLOCK_NOTE_XYLOPHONE, 0.5f, 1.2f);
                        shop.getTeam().getTeamUpgrades().put(value, level+1);

                        shop.getTeam().getPlayers().forEach(p -> {
                            UUID id = p.getId();
                            Player player1 = Bukkit.getPlayer(id);
                            if(player1 != null) {
                                player1.sendMessage(ChatColor.GREEN + e.getWhoClicked().getName() + " purchased " +
                                        ChatColor.GOLD + value.name() + " " + (level+1));
                            }
                        });
                    }).build());
        }
        evenlyDistribute(1, elementList.toArray(new MenuElement[0]));
    }
}
