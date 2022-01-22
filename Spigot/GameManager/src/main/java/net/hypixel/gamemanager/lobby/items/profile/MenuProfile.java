package net.hypixel.gamemanager.lobby.items.profile;

import net.hypixel.StaticConfig;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.math.NumberUtils;
import net.hypixel.util.ugmenus.Menu;
import net.hypixel.util.ugmenus.MenuElement;
import net.md_5.bungee.api.chat.BaseComponent;
import net.ultragrav.chat.builder.ChatBuilder;
import net.ultragrav.chat.converters.BungeeTextConverter;
import net.ultragrav.command.wrapper.chat.ClickUtil;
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
        setElement(2, new MenuElement(new ItemBuilder(Material.SKULL_ITEM, 1, 3)
                .setName(player.getPrefix() + player.getDisplayName())
                .setSkullOwner(player.getPlayer())
                .addLore(
                        "&7Hypixel Level: &6" + NumberUtils.formatFull(player.getNetworkLevel()),
                        "&7Achievement Points: &eTODO",
                        "&7Guild: &bTODO",
                        ""
                )
                .build()));

        setRow(1, new MenuElement(new ItemBuilder(Material.STAINED_GLASS_PANE, 1, (byte) 1).setName("&7").build()));

        MenuElement characterInformation = new MenuElement(new ItemBuilder(Material.SKULL_ITEM, 1, 3)
                .setName("&aCharacter Information")
                .setSkullOwner(player.getPlayer())
                .addLore(
                        "&7Rank: " + player.getRankName(), // TODO: MVP++ expiry
                        "",
                        "&7Level: &6" + NumberUtils.formatFull(player.getNetworkLevel()),
                        "&7Experience until next Level: &6TODO",
                        "&7Mystery Dust: &b" + NumberUtils.formatFull(player.getMysteryDust()),
                        "&7Quests Completed: &6TODO",
                        "&7Karma: &dTODO", // TODO: Starts at 1000
                        "&7Hypixel Gold: &6TODO",
                        "",
                        "&eClick to see the Hypixel Store link."
                )
                .build()
        ).setClickHandler(ev -> {
            ev.getWhoClicked().closeInventory();
            BaseComponent comp = new ChatBuilder("&eRanks, Mystery Boxes, Network Boosters, and more:\n")
                    .addText("&b" + StaticConfig.serverStoreFull, ClickUtil.url(StaticConfig.serverStoreFull))
                    .convert(BungeeTextConverter.INSTANCE);
            ev.getWhoClicked().spigot().sendMessage(comp);
        });
        setElement(22, characterInformation);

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
