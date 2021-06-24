package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.util.items.InvUtils;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.menus.Menu;
import net.hypixel.util.menus.MenuElement;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class MenuShop extends Menu {

    private Bedwars game;
    private BedwarsShop shop;
    private BedwarsShop.Section currentSection;

    public MenuShop(Bedwars game, BedwarsShop shop) {
        this.setTitle("Shop");
        this.setSize(6);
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
        for (BedwarsShop.Section section : shop.getSectionList()
        ) {
            if (column > 8)
                throw new IllegalStateException("Too many shop sections!");
            setElement(column++, new MenuElement(section.getDisplay()).clickBuilder().onLeftClick((e) -> currentSection = section).build()); //TODO play sound?
        }

        //Count resources that the player has
        ItemStack[] resources = new ItemStack[BedwarsResource.values().length];
        for (int i1 = 0; i1 < BedwarsResource.values().length; i1++) {
            resources[i1] = new ItemStack(BedwarsResource.values()[i1].getMaterial());
        }
        int[] countedResources = InvUtils.count(bedwarsPlayer.getPlayer(), resources);


        //Fill will section items
        List<MenuElement> elementList = new ArrayList<>();
        currentSection.getItemList().forEach(i -> {
            ShopItemData data = i.getData(bedwarsPlayer);
            boolean hasDescription = data.getDescription() != null && !data.getDescription().isEmpty();

            int resourceDiff = data.getCost() - countedResources[data.getResource().ordinal()];
            boolean canBuy = data.getBuyable().isAllowed() && resourceDiff >= 0;

            elementList.add(new MenuElement(new ItemBuilder(data.getItem())
                    .setName((canBuy ? "&a" : "&c") + data.getName())
                    .addLore("&7Cost: &" + data.getResource().getColorChar() + data.getCost() + " " + data.getResource().name().toLowerCase())
                    .addLore(hasDescription ? new String[]{""} : new String[0])
                    .addLore(hasDescription ? addToAllIn("&7", data.getDescription().split("\n")) : new String[0])//TODO give BedwarsResource a display name
                    .addLore(data.getBuyable().isAllowed() ? new String[0] : new String[]{"", data.getBuyable().getMessage()})
                    .addItemFlags(ItemFlag.HIDE_ENCHANTS)
                    .build()).clickBuilder().onLeftOrRightClick((e) -> {

                //Data may of changed, check if we can still buy this
                ShopItemData currentData = i.getData(bedwarsPlayer);
                if (!currentData.getBuyable().isAllowed() || !Objects.equals(currentData.getItem(), data.getItem())) {
                    build(player);
                    if (!Objects.equals(currentData.getItem(), data.getItem())) {
                        getElement(e.getSlot()).addTempLore(this, "&cCould not buy, try again!", 60);
                    }
                    ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_ITEM_BREAK, 0.5f, 0.8f);
                    return;
                }

                int missing;
                if ((missing = removeFromInventory(e.getWhoClicked().getInventory(), new ItemStack(currentData.getResource().getMaterial()), currentData.getCost())) != 0) {
                    build(player);
                    ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_ENDERMEN_TELEPORT, 0.5f, 1f);
                    e.getWhoClicked().sendMessage(ChatColor.RED + "You don't have enough " + new StringBuilder(data.getResource().name().toLowerCase())
                            .deleteCharAt(0).insert(0, data.getResource().name().substring(0, 1).toUpperCase().charAt(0)) + "! Need " + missing + " more!");
                    return;
                }

                if (currentData.getBuyCallback() != null) currentData.getBuyCallback().run();
                e.getWhoClicked().sendMessage(ChatColor.GREEN + "You purchased " + ChatColor.GOLD +
                        capitalizeFirstLetter(data.getName()));
                open(e.getWhoClicked());
            }).build());
        });

        fillRect(2, 1, 3, 7, elementList); //TODO give fillRect an alignment option (CENTER, LEFT, RIGHT)

    }

    public String capitalizeFirstLetter(String s) {
        String l = s.substring(0, 1).toUpperCase();
        return l + s.substring(1).toLowerCase();
    }

    public static String[] addToAllIn(String str, String[] arr) {
        for (int i = 0; i < arr.length; i++) {
            arr[i] = str + arr[i];
        }
        return arr;
    }

    public static int removeFromInventory(Inventory inventory, ItemStack stack, int amount) {
        if (stack == null)
            return amount;
        ItemStack[] contents = inventory.getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack curr = contents[i];
            if (curr == null || !stack.isSimilar(curr))
                continue;

            int am = curr.getAmount();
            if (am <= amount) {
                contents[i] = null;
                amount -= am;
            } else {
                curr.setAmount(am - amount);
                amount = 0;
            }
        }
        if (amount == 0) {
            inventory.setContents(contents);
        }
        return amount;
    }
}
