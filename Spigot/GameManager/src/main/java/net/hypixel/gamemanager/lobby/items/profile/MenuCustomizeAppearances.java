package net.hypixel.gamemanager.lobby.items.profile;

import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.util.TextUtils;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.ugmenus.Menu;
import net.hypixel.util.ugmenus.MenuElement;
import net.ultragrav.chat.formatting.TextColor;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;

public class MenuCustomizeAppearances extends Menu {
    private LobbyPlayer<?> player;

    public MenuCustomizeAppearances(LobbyPlayer<?> player) {
        super("&8Customize Appearances", 4);
        this.player = player;
    }

    @Override
    public void setup(HumanEntity pl) {
        MenuElement rankColor = new MenuElement(new ItemBuilder(Material.INK_SACK)
                .setName("&aMVP+ Rank Color")
                .addLore(
                        "&7Players ranked &bMVP&c+",
                        "&7can unlock and switch the",
                        "&7color of their +.",
                        "",
                        "&eClick to change!"
                )
                .build()
        ).setClickHandler(ev -> new MenuRankColor(player).open(ev.getWhoClicked()));
        setElement(10, rankColor);

        MenuElement back = new MenuElement(new ItemBuilder(Material.ARROW)
                .setName("&aGo Back")
                .addLore("&7To My Profile")
                .build()
        ).setClickHandler(ev -> new MenuProfile(player).open(ev.getWhoClicked()));
        setElement(31, back);
    }
}
