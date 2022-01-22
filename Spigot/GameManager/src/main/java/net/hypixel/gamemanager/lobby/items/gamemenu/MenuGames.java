package net.hypixel.gamemanager.lobby.items.gamemenu;

import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.network.base.control.MasterController;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.util.FutureUtil;
import net.hypixel.util.TextUtils;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.ugmenus.Menu;
import net.hypixel.util.ugmenus.MenuElement;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;

public class MenuGames extends Menu {
    private LobbyPlayer<?> player;

    public MenuGames(LobbyPlayer<?> pl) {
        super("Game Menu", 6);

        this.player = pl;
    }

    @Override
    public void setup(HumanEntity player) {
        setElement(0, new MenuElement(new ItemBuilder(Material.BED)
                .setName("Bed Wars")
                .addLore("This is totally what this menu is supposed to look like!")
                .build()
        ).setClickHandler(ev -> {
            MasterController controller = this.player.parent.connectionManager.controller;
            controller.assignLobby(GameTypes.BEDWARS)
                    .thenApply(res -> res.serverInfo)
                    .thenApply(FutureUtil.nonNull("&cNo lobby of that type found!"))
                    .thenCompose(info -> controller.movePlayerServer(ev.getWhoClicked().getUniqueId(), info))
                    .exceptionally(FutureUtil.acceptError(str -> TextUtils.send(ev.getWhoClicked(), str)));
            ev.getWhoClicked().closeInventory();
        }));
    }
}
