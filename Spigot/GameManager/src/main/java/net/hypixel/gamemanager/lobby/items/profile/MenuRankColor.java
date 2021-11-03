package net.hypixel.gamemanager.lobby.items.profile;

import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.util.TextUtils;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.ugmenus.Menu;
import net.hypixel.util.ugmenus.MenuElement;
import net.md_5.bungee.api.chat.TextComponent;
import net.ultragrav.chat.formatting.TextColor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;

public class MenuRankColor extends Menu {
    private LobbyPlayer<?> player;

    public MenuRankColor(LobbyPlayer<?> player) {
        super("&8Rank Color", 5);
        this.player = player;
    }

    @Override
    public void setup(HumanEntity pl) {
        setElement(10, createElement(TextColor.RED, Material.INK_SACK, 1));
        setElement(11, createElement(TextColor.GOLD, Material.INK_SACK, 14));
        setElement(12, createElement(TextColor.GREEN, Material.INK_SACK, 10));
        setElement(13, createElement(TextColor.YELLOW, Material.INK_SACK, 11));
        setElement(14, createElement(TextColor.LIGHT_PURPLE, Material.INK_SACK, 9));
        setElement(15, createElement(TextColor.WHITE, Material.INK_SACK, 15));
        setElement(16, createElement(TextColor.BLUE, Material.INK_SACK, 12));
        setElement(19, createElement(TextColor.DARK_GREEN, Material.INK_SACK, 2));
        setElement(20, createElement(TextColor.DARK_RED, Material.REDSTONE, 0));
        setElement(21, createElement(TextColor.DARK_AQUA, Material.INK_SACK, 6));
        setElement(22, createElement(TextColor.DARK_PURPLE, Material.INK_SACK, 5));
        setElement(23, createElement(TextColor.DARK_GRAY, Material.INK_SACK, 8));
        setElement(24, createElement(TextColor.BLACK, Material.INK_SACK, 0));
        setElement(25, createElement(TextColor.DARK_BLUE, Material.INK_SACK, 4));

        setElement(44, getMElement());

        MenuElement back = new MenuElement(new ItemBuilder(Material.ARROW)
                .setName("&aGo Back")
                .addLore("&7To Customize Appearances")
                .build()
        ).setClickHandler(ev -> new MenuCustomizeAppearances(player).open(ev.getWhoClicked()));
        setElement(40, back);
    }

    private MenuElement createElement(TextColor color, Material mat, int data) {
        // TODO: Check unlocked
        boolean selected = player.getPlusColor().equals(color.name());
        boolean canAccess = true;
        ItemBuilder item = new ItemBuilder(mat, 1, (byte) data)
                .setName((canAccess ? "&a" : "&c") + TextUtils.formatEnumName(color) + " Rank Color");
        if (color == TextColor.RED) {
            item.addLore("&7The default color for &bMVP&c+");
        } else {
            item.addLore(
                    "&7Changes the color of the plus in &bMVP&c+",
                    "&7to " + TextUtils.formatEnumName(color).toLowerCase() + ", turning it into &bMVP&" + color.getCode() + "+",
                    "",
                    "&7Shown in tab list also when chatting",
                    "&7and joining lobbies."
            );
        }
        item.addLore("");
        if (selected) {
            item.addLore("&aCurrently selected!");
        } else if (canAccess) {
            item.addLore("&eClick to select!");
        } else {
            String req = "TODO: Requirement";
            item.addLore(req);
        }

        MenuElement ret = new MenuElement(item.build());

        if (canAccess && !selected) {
            ret.setClickHandler(ev -> {
                player.setPlusColor(color.name());
                open(ev.getWhoClicked());
            });
        }

        return ret;
    }

    private MenuElement getMElement() {
        TextColor selected = TextColor.valueOf(player.getMColor());
        TextColor other = selected == TextColor.GOLD ? TextColor.AQUA : TextColor.GOLD;

        return new MenuElement(new ItemBuilder(Material.NETHER_STAR)
                .setName("&aToggle Prefix Color")
                .addLore(
                        "&7Selected: &" + selected.getCode() + TextUtils.formatEnumName(selected),
                        "",
                        "&7Click to change the color to &" + other.getCode() + TextUtils.formatEnumName(other)
                )
                .build()
        ).setClickHandler(ev -> {
            player.setMColor(other.name());
            open(ev.getWhoClicked());
        });
    }
}
