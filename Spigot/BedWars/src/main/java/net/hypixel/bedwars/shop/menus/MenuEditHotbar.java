package net.hypixel.bedwars.shop.menus;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.bedwars.shop.*;
import net.hypixel.util.TextUtils;
import net.hypixel.util.items.InvUtils;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.ugmenus.Menu;
import net.hypixel.util.ugmenus.MenuElement;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class MenuEditHotbar extends Menu {
    private Bedwars game;
    private MenuShop shop;

    public MenuEditHotbar(Bedwars game, MenuShop shop) {
        super("&8Hotbar Manager", 6);
        this.game = game;
        this.shop = shop;
    }

    @Override
    public void setup(HumanEntity player) {
        BedwarsPlayer bedwarsPlayer = game.getPlayerManager().getPlayer(player);

        if (bedwarsPlayer == null) {
            //Couldn't find BedwarsPlayer instance
            setElement(4, new MenuElement(new ItemBuilder(Material.REDSTONE_BLOCK).setName("&cError: couldn't find player data!").build()));
            return;
        }

        HotbarSettings settings = new HotbarSettings(bedwarsPlayer);

        setElement(3, new MenuElement(new ItemBuilder(Material.ARROW)
                .setName("&aGo Back")
                .addLore("&7To Quick Buy")
                .build()
        ).setClickHandler(ev -> shop.open(ev.getWhoClicked())));

        setElement(5, new MenuElement(new ItemBuilder(Material.BARRIER)
                .setName("&cReset to Default")
                .addLore(
                        "&7Reset your hotbar to the",
                        "&7default."
                )
                .build()
        ).setClickHandler(ev -> {

        }));

        setElement(19, getCatElement(ShopCategory.BLOCKS));
        setElement(20, getCatElement(ShopCategory.MELEE));
        setElement(21, getCatElement(ShopCategory.TOOLS));
        setElement(22, getCatElement(ShopCategory.RANGED));
        setElement(23, getCatElement(ShopCategory.POTIONS));
        setElement(24, getCatElement(ShopCategory.UTILITY));
        setElement(25, getCatElement(ShopCategory.COMPASS));

        setRow(3, new MenuElement(new ItemBuilder(Material.STAINED_GLASS_PANE, 1, (byte) 7)
                .setName("&8⬆ &7Categories")
                .addLore("&8⬇ &7Hotbar")
                .build()));

        for (int i = 0; i < 9; i++)
            setElement(36+i, getHotbarSlot(settings, i));
    }

    @Override
    public void onClose(InventoryCloseEvent event) {
        HumanEntity player = event.getPlayer();
        if (player.getItemOnCursor() != null)
            player.setItemOnCursor(null);
    }

    private MenuElement getCatElement(ShopCategory category) {
        return new MenuElement(new ItemBuilder(category.getDisplay())
                .addLore(
                        "&7Drag this to a hotbar slot below",
                        "&7to favor that slot when",
                        "&7purchasing an item in this",
                        "&7category or on spawn.",
                        "",
                        "&eClick to drag!"
                )
                .build()
        ).setClickHandler(ev -> {
            ev.getWhoClicked().setItemOnCursor(ev.getCurrentItem());
        });
    }

    private MenuElement getHotbarSlot(HotbarSettings settings, int slot) {
        ShopCategory cat = settings.hotbarSettings[slot];
        return new MenuElement(cat == null ? null : new ItemBuilder(cat.getDisplay())
                .addLore(
                        "&7" + TextUtils.capitalizeFirstLetter(cat.name()) + " items will prioritize this",
                        "&7slot!",
                        "",
                        "&eClick to remove!"
                )
                .build()
        ).setClickHandler(ev -> {
            ItemStack cursor = ev.getWhoClicked().getItemOnCursor();
            ShopCategory newCat = null;
            if (cursor != null && cursor.getType() != Material.AIR) {
                newCat = ShopCategory.valueOf(TextUtils.removeColor(cursor.getItemMeta().getDisplayName()).toUpperCase());
            }

            BedwarsPlayer bpl = game.getPlayerManager().getPlayer(ev.getWhoClicked());
            settings.hotbarSettings[slot] = newCat;
            settings.save(bpl);

            open(ev.getWhoClicked());
        });
    }
}
