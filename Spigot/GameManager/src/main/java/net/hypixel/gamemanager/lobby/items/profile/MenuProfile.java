package net.hypixel.gamemanager.lobby.items.profile;

import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.ugmenus.Menu;
import net.hypixel.util.ugmenus.MenuElement;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;

public class MenuProfile extends Menu {
    private LobbyPlayer<?> player;

    public MenuProfile(LobbyPlayer<?> player) {
        super("&8My Profile", 6);
        this.player = player;
    }

    @Override
    public void setup(HumanEntity pl) {
        setRow(1, new MenuElement(new ItemBuilder(Material.STAINED_GLASS_PANE, 1, (byte) 1).setName("&7").build()));

        MenuElement customizeAppearance = new MenuElement(new ItemBuilder(Material.LEATHER_CHESTPLATE)
                .setName("&aCustomize Appearances")
                .setLeatherColour(0x2626A6)
                .addLore(
                        "",
                        "&7Customize the following visual",
                        "&7options for your player!",
                        "&f ▪ MVP+ Rank Color",
                        "&f ▪ Punch Messages",
                        "&f ▪ Glow",
                        "&f ▪ Status",
                        "",
                        "&eClick to view!"
                )
                .build()
        ).setClickHandler(ev -> new MenuCustomizeAppearances(player).open(ev.getWhoClicked()));
        setElement(29, customizeAppearance);
    }
}
