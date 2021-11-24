package net.hypixel.gamemanager.lobby.items.lobbyselector;

import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.network.base.server.BasicServerReport;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.ugmenus.Menu;
import net.hypixel.util.ugmenus.MenuElement;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;

import java.util.List;

public class MenuLobbySelector extends Menu {
    private LobbyPlayer<?> player;
    private int page = 0;
    private String gameType;

    public MenuLobbySelector(LobbyPlayer<?> player) {
        super("&8" + (player.parent.config.gameType == null ? "Main" : player.parent.config.gameType.cleanName) + " Lobby Selector", player.parent.currentLobbiesOfType.size() > 45 ? 6 : (player.parent.currentLobbiesOfType.size() + 8) / 9);

        this.player = player;
        this.gameType = player.parent.config.gameType == null ? "Main" : player.parent.config.gameType.cleanName;
    }

    @Override
    public void setup(HumanEntity pl) {
        List<BasicServerReport> servers = player.parent.currentLobbiesOfType;

        for (int i = 0; i < servers.size(); i++) {
            setElement(i, generateServerElement(i + page * 45, servers.get(i + page * 45)));
        }

        if (servers.size() > 45) {
            MenuElement gameMenu = new MenuElement(new ItemBuilder(Material.COMPASS)
                    .setName("&aGame Menu")
                    .addLore(
                            "&7Click to open the Game Menu!"
                    )
                    .build()
            ).setClickHandler(ev -> {
                // TODO: MenuGames
            });
            setElement(49, gameMenu);

            if (page > 0) {
                MenuElement prevItem = new MenuElement(new ItemBuilder(Material.ARROW)
                        .setName("&aPrevious Page")
                        .addLore(
                                "&7Click to go to the previous page!"
                        )
                        .build()
                ).setClickHandler(ev -> {
                    page--;
                    open(ev.getWhoClicked());
                });
                setElement(48, prevItem);
            }

            if (page < servers.size() / 45) {
                MenuElement nextItem = new MenuElement(new ItemBuilder(Material.ARROW)
                        .setName("&aNext Page")
                        .addLore(
                                "&7Click to go to the next page!"
                        )
                        .build()
                ).setClickHandler(ev -> {
                    page++;
                    open(ev.getWhoClicked());
                });
                setElement(48, nextItem);
            }
        }
    }

    private MenuElement generateServerElement(int num, BasicServerReport report) {
        boolean isCurrent = num == player.parent.lobbyId;
        boolean canJoin = !isCurrent && report.getNumPlayers() < 120;

        ItemBuilder item = new ItemBuilder(Material.QUARTZ_BLOCK);
        if (isCurrent)
            item.setType(Material.STAINED_CLAY)
                    .setDurability((short) 14);
        item.setName((canJoin ? "&a" : "&c") + gameType + " Lobby #" + (num + 1));
        item.addLore("&7Players: " + report.getNumPlayers() + "/120", "");
        if (isCurrent) {
            item.addLore("&cAlready connected!");
        } else if (canJoin) {
            item.addLore("&eClick to connect!");
        } else {
            item.addLore("&cFull!");
        }

        MenuElement ret = new MenuElement(item.build());
        if (canJoin) {
            ret.setClickHandler(ev -> {
                player.parent.connectionManager.controller.movePlayerServer(ev.getWhoClicked().getUniqueId(), report.getServerInfo()).queue();
                ev.getWhoClicked().closeInventory();
            });
        }
        ret.updateInterval(50).updater(el -> {
            BasicServerReport newReport = player.parent.currentLobbiesOfType.get(num);
            boolean newIsCurrent = num == player.parent.lobbyId;
            boolean newCanJoin = !isCurrent && newReport.getNumPlayers() < 120;

            el.setName((newCanJoin ? "&a" : "&c") + gameType + " Lobby #" + (num + 1))
                    .setLoreLine(0, "&7Players: " + newReport.getNumPlayers() + "/120")
                    .setLoreLine(2, newIsCurrent ? "&cAlready connected!" : (newCanJoin ? "&eClick to connect!" : "&cFull!"));
        });
        return ret;
    }
}
