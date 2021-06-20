package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.util.collections.Triplet;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.menus.Menu;
import net.hypixel.util.menus.MenuElement;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MenuShop extends Menu {

    private Bedwars game;
    private BedwarsShop shop;
    private BedwarsShop.Section currentSection;

    public MenuShop(Bedwars game, BedwarsShop shop) {
        this.game = game;
        this.shop = shop;
        currentSection = shop.getDefaultSection();
    }

    @Override
    public void build(UUID player) {
        BedwarsPlayer bedwarsPlayer = game.getPlayerManager().getPlayer(player);

        if (bedwarsPlayer == null) {
            //Couldn't find BedwarsPlayer instance
            setElement(4, new MenuElement(new ItemBuilder(Material.REDSTONE_BLOCK).setName("&cError: couldn't find player data!").build()));
            return;
        }

        //Fill top row with sections
        int column = 1;
        for (BedwarsShop.Section section : shop.getSectionList()) {
            if (column > 8)
                throw new IllegalStateException("Too many shop sections!");
            setElement(column++, new MenuElement(section.getDisplay()).clickBuilder().onLeftClick((e) -> currentSection = section).build()); //TODO play sound?
        }

        //Fill will section items
        List<MenuElement> elementList = new ArrayList<>();
        currentSection.getItemList().forEach(i -> {
            Triplet<ItemStack, BedwarsResource, Integer> data = i.get(bedwarsPlayer);
            elementList.add(new MenuElement(new ItemBuilder(data.getA()).addLore("", data.getC() + " " + data.getB().name()) //TODO give BedwarsResource a display name
                    .build()).clickBuilder().onLeftOrRightClick((e) -> e.getWhoClicked().getInventory().addItem(data.getA())).build());
        });

        fillRect(2, 1, 3, 8, elementList); //TODO give fillRect an alignment option (CENTER, LEFT, RIGHT)

    }
}
