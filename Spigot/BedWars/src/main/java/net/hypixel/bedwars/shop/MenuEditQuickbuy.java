package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.util.items.InvUtils;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.menus.Menu;
import net.hypixel.util.menus.MenuElement;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class MenuEditQuickbuy extends Menu {
    private Bedwars game;
    private MenuShop shop;
    private ShopElement element;
    private String elId;

    public MenuEditQuickbuy(Bedwars game, MenuShop shop, ShopElement el) {
        this.setTitle("&8Adding to Quick Buy...");
        this.setSize(6);
        this.game = game;
        this.shop = shop;
        this.element = el;
        this.elId = ShopElement.REGISTRY.getIdentifier(this.element);
    }

    @Override
    public void build(UUID player) {
        setAll(null);

        BedwarsPlayer bedwarsPlayer = game.getPlayerManager().getPlayer(player);

        if (bedwarsPlayer == null) {
            //Couldn't find BedwarsPlayer instance
            setElement(4, new MenuElement(new ItemBuilder(Material.REDSTONE_BLOCK).setName("&cError: couldn't find player data!").build()));
            return;
        }

        QuickAccessSection quickBuy = new QuickAccessSection(bedwarsPlayer);
        setElement(0, new MenuElement(quickBuy.getDisplay()).clickBuilder().onLeftClick(e -> {
            open(e.getWhoClicked());
        }).build());

        //Count resources that the player has
        ItemStack[] resources = new ItemStack[BedwarsResource.values().length];
        for (int i1 = 0; i1 < BedwarsResource.values().length; i1++) {
            resources[i1] = new ItemStack(BedwarsResource.values()[i1].getMaterial());
        }
        int[] countedResources = InvUtils.count(bedwarsPlayer.getPlayer(), resources);

        ShopItemData eldata = element.getData(bedwarsPlayer);
        int elresourceDiff = eldata.getCost() - countedResources[eldata.getResource().ordinal()];
        boolean elcanBuy = eldata.getBuyable().isAllowed() && elresourceDiff <= 0;
        boolean elhasDescription = eldata.getDescription() != null && !eldata.getDescription().isEmpty();
        setElement(4, new MenuElement(new ItemBuilder(eldata.getItem())
                .setName((elcanBuy ? "&a" : "&c") + eldata.getName())
                .addLore("&7Cost: &" + eldata.getResource().getColorChar() + eldata.getCost() + " " +
                        eldata.getResource().getName(eldata.getCost()))
                .addLore(elhasDescription ? "" : null)
                .addLore(elhasDescription ? addToAllIn("&7", eldata.getDescription().split("\n")) : new String[0])
                .addLore("")
                .addLore("&eAdding item to Quick Slot!")
                .addItemFlags(ItemFlag.HIDE_ENCHANTS)
                .build()));

        AtomicInteger slot = new AtomicInteger();
        //Fill will section items
        List<MenuElement> elementList = new ArrayList<>();
        quickBuy.getItemList().forEach(i -> {
            int s = slot.getAndIncrement();
            if (i == null) {
                elementList.add(new MenuElement(new ItemBuilder(Material.STAINED_GLASS_PANE, 1, (byte) 14)
                        .setName("&cEmpty slot!")
                        .addLore("&eClick to set!")
                        .build()).setClickHandler((e, info) -> {
                            String[] favs = bedwarsPlayer.getFavorites();
                            for (int j = 0; j < favs.length; j++) {
                                if (favs[j].equals(elId)) {
                                    favs[j] = "null";
                                }
                            }
                            favs[s] = elId;
                            bedwarsPlayer.setFavorites(favs);
                            ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.BLOCK_NOTE_PLING, 0.8f, 2.0f);
                            shop.open(e.getWhoClicked());
                        }
                ));
                return;
            }
            ShopItemData data = i.getData(bedwarsPlayer);

            int resourceDiff = data.getCost() - countedResources[data.getResource().ordinal()];
            boolean canBuy = data.getBuyable().isAllowed() && resourceDiff <= 0;

            elementList.add(new MenuElement(new ItemBuilder(data.getItem())
                    .setName((canBuy ? "&a" : "&c") + data.getName())
                    .addLore("&eClick to replace!")
                    .addItemFlags(ItemFlag.HIDE_ENCHANTS)
                    .build()).setClickHandler((e, info) -> {
                        String[] favs = bedwarsPlayer.getFavorites();
                        for (int j = 0; j < favs.length; j++) {
                            if (favs[j].equals(elId)) {
                                favs[j] = "null";
                            }
                        }
                        favs[s] = elId;
                        bedwarsPlayer.setFavorites(favs);
                        ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.BLOCK_NOTE_PLING, 0.8f, 2.0f);
                        shop.open(e.getWhoClicked());
                    }
            ));
        });

        fillRect(2, 1, 4, 7, elementList); //TODO give fillRect an alignment option (CENTER, LEFT, RIGHT)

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
