package net.hypixel.bedwars.shop.menus;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.bedwars.teams.TeamUpgradeType;
import net.hypixel.bedwars.teams.trap.TeamTrap;
import net.hypixel.util.TextUtils;
import net.hypixel.util.collections.pairs.Pair;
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

import java.util.UUID;

public class MenuTeamShop extends Menu {
    private final BedwarsTeam team;

    public MenuTeamShop(BedwarsTeam team) {
        super("&8Upgrades & Traps", 5);
        this.team = team;
    }

    @Override
    public void setup(HumanEntity player) {
        BedwarsPlayer bedwarsPlayer = team.getGame().getPlayerManager().getPlayer(player);

        int diamonds = InvUtils.count(bedwarsPlayer.getPlayer(), new ItemStack(BedwarsResource.DIAMOND.getMaterial()))[0];

        setElement(10, createBuyElement(diamonds, TeamUpgradeType.SHARPNESS));
        setElement(11, createBuyElement(diamonds, TeamUpgradeType.PROTECTION));
        setElement(12, createBuyElement(diamonds, TeamUpgradeType.HASTE));
        setElement(19, createBuyElement(diamonds, TeamUpgradeType.FORGE));
        setElement(20, createBuyElement(diamonds, TeamUpgradeType.HEAL_POOL));
        setElement(21, createBuyElement(diamonds, TeamUpgradeType.DRAGON_BUFF));

        setElement(14, createTrapBuyElement(diamonds, TeamTrap.BLIND_SLOW));
        setElement(15, createTrapBuyElement(diamonds, TeamTrap.COUNTER));
        setElement(16, createTrapBuyElement(diamonds, TeamTrap.ALARM));
        setElement(23, createTrapBuyElement(diamonds, TeamTrap.MINING_FAT));

        setRow(3, new MenuElement(new ItemBuilder(Material.STAINED_GLASS_PANE, 1, (byte) 8)
                .setName("&8⬆ &7Purchasable")
                .addLore("&8⬇ &7Trap Queue")
                .build()));

        setElement(39, createTrapElement(0));
        setElement(40, createTrapElement(1));
        setElement(41, createTrapElement(2));
    }

    private MenuElement createBuyElement(int diamonds, TeamUpgradeType type) {
        int level = team.getTeamUpgrades().get(type);

        int cost = type.getCosts()[Math.min(type.getMax() - 1, level)];

        String[] costStrings = new String[type.getMax()];
        if (type.getMax() > 1) {
            for (int i = 0; i < type.getMax(); i++) {
                String p = TextUtils.capitalizeFirstLetter(type.name()) + " " + NumberUtils.toRoman(i + 1);
                if (type.getCostStrings() != null)
                    p = type.getCostStrings()[i];
                costStrings[i] = (level > i ? "&a" : "&7") + "Tier " + (i + 1) + ": " +
                        p + ", &b" +
                        type.getCosts()[i] + " Diamonds";
            }
        } else if (type.getMax() == 1) {
            costStrings[0] = "&7Cost: &b" + cost + " Diamonds";
        }

        ItemBuilder icon = new ItemBuilder(type.getIcon());
        if (type.getNameStrings() != null) {
            icon.setName(type.getNameStrings()[Math.min(type.getMax() - 1, level)]);
        }

        return new MenuElement(new ItemBuilder(type.getIcon())
                .setName((diamonds >= cost ? "&a" : "&c") + icon.getName() +
                        (type.getMax() <= 1 ? "" : " " + NumberUtils.toRoman(Math.min(type.getMax(), level + 1))))
                .addLore(MenuShop.addToAllIn("&7", type.getDescription().split("\n")))
                .addLore("")
                .addLore(costStrings)
                .addLore("", level >= type.getMax() ? "&aMAXED" : (diamonds >= cost ? "&eClick to purchase!" : "&cYou don't have enough Diamonds!"))
                .build())
                .leftClick((e) -> {
                    BedwarsPlayer player = team.getGame().getPlayerManager().getPlayer(e.getWhoClicked());

                    int currentLevel = team.getTeamUpgrades().get(type); //Get current level, as it may have changed

                    if (currentLevel >= type.getMax()) {
                        setup(e.getWhoClicked());
                        ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_ENDERMEN_TELEPORT, 1f, 0.8f);
                        player.sendMessage("&cYou have already reached the max level!");
                        return;
                    }

                    int missing;
                    if ((missing = MenuShop.removeFromInventory(e.getWhoClicked().getInventory(), new ItemStack(Material.DIAMOND),
                            type.getCosts()[currentLevel])) != 0) {
                        setup(e.getWhoClicked());
                        ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_ENDERMEN_TELEPORT, 1f, 0.8f);
                        player.sendMessage("&cYou don't have enough Diamonds! Need " + missing + " more!");
                        return;
                    }
                    ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.BLOCK_NOTE_PLING, 1f, 2.0f);
                    team.getTeamUpgrades().put(type, level + 1);

                    team.getPlayers().forEach(p -> {
                        UUID id = p.getId();
                        Player player1 = Bukkit.getPlayer(id);
                        if (player1 != null) {
                            player1.playSound(player1.getLocation(), Sound.BLOCK_NOTE_PLING, 1f, 2.0f);
                            player1.sendMessage(ChatColor.GREEN + e.getWhoClicked().getName() + " purchased " +
                                    ChatColor.GOLD + TextUtils.capitalizeFirstLetter(type.name()) + " " + NumberUtils.toRoman(level + 1));
                        }
                    });
                    open(e.getWhoClicked());
                });
    }

    private MenuElement createTrapBuyElement(int diamonds, TeamTrap trap) {
        int level = team.getTraps().size();

        int cost = 1 << Math.min(2, level);

        ItemBuilder item = new ItemBuilder(trap.getIcon())
                .setName((diamonds >= cost ? "&e" : "&c") + trap.getHandler().getName())
                .addLore(MenuShop.addToAllIn("&7", trap.getDescription().split("\n")))
                .addLore("");
        if (level > 2) {
            item.addLore("&cTraps queue full!");
        } else {
            item.addLore("&7Cost: &b" + cost + " Diamonds")
                    .addLore("", diamonds >= cost ? "&eClick to purchase!" : "&cYou don't have enough Diamonds!");
        }

        return new MenuElement(item.build())
                .leftClick((e) -> {
                    BedwarsPlayer bedwarsPlayer = team.getGame().getPlayerManager().getPlayer(e.getWhoClicked());

                    int currentLevel = team.getTraps().size(); //Get current level, as it may have changed
                    int currentCost = 1 << currentLevel;

                    if (currentLevel > 2) {
                        setup(e.getWhoClicked());
                        ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_ENDERMEN_TELEPORT, 1f, 0.8f);
                        bedwarsPlayer.sendMessage("&cThe trap queue is full! Wait for an enemy player to trigger a trap.");
                        return;
                    }

                    int missing;
                    if ((missing = MenuShop.removeFromInventory(e.getWhoClicked().getInventory(), new ItemStack(Material.DIAMOND), currentCost)) != 0) {
                        setup(e.getWhoClicked());
                        ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_ENDERMEN_TELEPORT, 1f, 0.8f);
                        bedwarsPlayer.sendMessage("&cYou don't have enough Diamonds! Need " + missing + " more!");
                        return;
                    }
                    ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.BLOCK_NOTE_PLING, 1f, 2.0f);
                    team.getTraps().add(new Pair<>(trap, bedwarsPlayer));

                    team.getPlayers().forEach(p -> {
                        UUID id = p.getId();
                        Player player1 = Bukkit.getPlayer(id);
                        if (player1 != null) {
                            player1.playSound(player1.getLocation(), Sound.BLOCK_NOTE_PLING, 1f, 2.0f);
                            player1.sendMessage(ChatColor.GREEN + e.getWhoClicked().getName() + " purchased " +
                                    ChatColor.GOLD + trap.getHandler().getName() + " " + NumberUtils.toRoman(level + 1));
                        }
                    });
                    open(e.getWhoClicked());
                });
    }

    private static final String[] grammarEnum = {"first", "second", "third"};

    private MenuElement createTrapElement(int num) {
        int trapLevel = team.getTraps().size();
        int cost = 1 << trapLevel;

        Pair<TeamTrap, BedwarsPlayer> trap = null;
        if (num < trapLevel)
            trap = team.getTraps().get(num);

        ItemBuilder item;
        if (trap == null) {
            item = new ItemBuilder(Material.STAINED_GLASS, num + 1, (byte) 8)
                    .setName("&cTrap #" + (num + 1) + ": No Trap!");
        } else {
            item = new ItemBuilder(trap.getLeft().getIcon())
                    .setAmount(num + 1)
                    .setName("&aTrap #" + (num + 1) + ": " + trap.getLeft().getHandler().getName())
                    .addLore(MenuShop.addToAllIn("&7", trap.getLeft().getDescription().split("\n")))
                    .addLore("");
        }

        item.addLore(
                "&7The " + grammarEnum[num] + " enemy to walk into",
                "&7your base will trigger this",
                "&7trap!"
        );

        if (trap == null) {
            item.addLore(
                    "",
                    "&7Purchasing a trap will queue it",
                    "&7here. Its cost will scale based",
                    "&7on the number of traps queued.",
                    "",
                    "&7Next trap: &b" + cost + " Diamonds"
            );
        } else {
            item.addLore(
                    "",
                    "&7Queued by: " + trap.getRight().getDisplayName() // Technically wrong
            );
        }

        return new MenuElement(item.build());
    }
}
