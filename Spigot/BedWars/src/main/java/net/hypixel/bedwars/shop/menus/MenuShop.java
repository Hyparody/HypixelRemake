package net.hypixel.bedwars.shop.menus;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsMode;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.event.BedwarsPlayerBuyItemEvent;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.bedwars.shop.BedwarsShop;
import net.hypixel.bedwars.shop.QuickAccessSection;
import net.hypixel.bedwars.shop.ShopItemData;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.items.InvUtils;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.ugmenus.Menu;
import net.hypixel.util.ugmenus.MenuElement;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class MenuShop extends Menu {
    private Bedwars game;
    private BedwarsShop shop;
    private BedwarsShop.Section currentSection;

    public MenuShop(Bedwars game, BedwarsShop shop) {
        super("Shop", 6);
        this.game = game;
        this.shop = shop;
    }

    @Override
    public void setup(HumanEntity player) {
        clear();

        BedwarsMode mode = game.getMode();
        BedwarsPlayer bedwarsPlayer = game.getPlayerManager().getPlayer(player);

        if (bedwarsPlayer == null) {
            //Couldn't find BedwarsPlayer instance
            setElement(4, new MenuElement(new ItemBuilder(Material.REDSTONE_BLOCK).setName("&cError: couldn't find player data!").build()));
            return;
        }

        //Fill top row with sections
        int column = 1;
        int selected = 0;

        QuickAccessSection quickBuy = new QuickAccessSection(bedwarsPlayer);
        setElement(0, new MenuElement(quickBuy.getDisplay())).getHandler().leftClick(e -> {
            currentSection = null;
            open(e.getWhoClicked());
        });

        if (currentSection == null || currentSection instanceof QuickAccessSection) currentSection = quickBuy;

        List<BedwarsShop.Section> sectionList = shop.getSectionList();
        for (int i = 0, sectionListSize = sectionList.size(); i < sectionListSize; i++) {
            BedwarsShop.Section section = sectionList.get(i);
            if (column > 8)
                throw new IllegalStateException("Too many shop sections!");
            if (section.equals(currentSection))
                selected = i + 1;
            setElement(column++, new MenuElement(section.getDisplay()).setClickHandler(e -> {
                currentSection = section;
                open(e.getWhoClicked());
            }));
        }

        ItemBuilder categoryPointer = new ItemBuilder(Material.STAINED_GLASS_PANE, 1, DyeColor.GRAY.getWoolData())
                .setName("&8⬆ &7Category").addLore("&8⬇ &7Items");
        ItemBuilder categoryPointerGreen = new ItemBuilder(Material.STAINED_GLASS_PANE, 1, DyeColor.GREEN.getWoolData())
                .setName("&8⬆ &7Category").addLore("&8⬇ &7Items");
        setRow(1, new MenuElement(categoryPointer.build()));
        setElement(9 + selected, new MenuElement(categoryPointerGreen.build()));

        //Count resources that the player has
        ItemStack[] resources = new ItemStack[BedwarsResource.values().length];
        for (int i1 = 0; i1 < BedwarsResource.values().length; i1++) {
            resources[i1] = new ItemStack(BedwarsResource.values()[i1].getMaterial());
        }
        int[] countedResources = InvUtils.count(bedwarsPlayer.getPlayer(), resources);


        //Fill will section items
        AtomicInteger slot = new AtomicInteger();
        List<MenuElement> elementList = new ArrayList<>();
        currentSection.getItemList().forEach(i -> {
            int s = slot.getAndIncrement();
            if (i == null) {
                elementList.add(new MenuElement(new ItemBuilder(Material.STAINED_GLASS_PANE, 1, (byte) 14).setName("&cEmpty slot!").addLore("&7This is a Quick Buy Slot!", "&bSneak Click&7 any item in the", "&7shop to add it here.").build()));
                return;
            }
            ShopItemData data = i.getData(bedwarsPlayer);
            boolean hasDescription = data.getDescription() != null && !data.getDescription().isEmpty();

            int cost = data.getCost(mode);
            int resourceDiff = cost - countedResources[data.getResource().ordinal()];
            boolean canBuy = data.getBuyable().isAllowed() && resourceDiff <= 0;

            elementList.add(new MenuElement(new ItemBuilder(data.getItem())
                    .setName((canBuy ? "&a" : "&c") + data.getName())
                    .addLore("&7Cost: &" + data.getResource().getColorChar() + cost + " " +
                            (cost != 1 ? data.getResource().getNamePlural() : data.getResource().getName()))
                    .addLore(hasDescription ? "" : null)
                    .addLore(hasDescription ? addToAllIn("&7", data.getDescription().split("\n")) : new String[0])//TODO give BedwarsResource a display name
                    .addLore("")
                    .addLore(currentSection == quickBuy ? "&bSneak Click to remove from Quick Buy!" : (quickBuy.getItemList().contains(i) ? null : "&bSneak Click to add to Quick Buy!"))
                    .addLore(data.getBuyable().isAllowed() ?
                            (resourceDiff <= 0 ? "&eClick to purchase!" : "&cYou don't have enough &c" + data.getResource().getNamePlural() + "!") :
                            data.getBuyable().getInventory())
                    .addItemFlags(ItemFlag.HIDE_ENCHANTS)
                    .build()
            ).setClickHandler(e -> {
                if (e.getClick().isShiftClick()) {
                    if (currentSection == quickBuy) {
                        String[] favs = bedwarsPlayer.getFavorites();
                        favs[s] = "null";
                        bedwarsPlayer.setFavorites(favs);
                        ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.BLOCK_NOTE_PLING, 0.8f, 2.0f);
                        open(e.getWhoClicked());
                    } else {
                        new MenuEditQuickbuy(game, this, i).open(e.getWhoClicked());
                        currentSection = null;
                    }
                    return;
                }

                //Data may of changed, check if we can still buy this
                ShopItemData currentData = i.getData(bedwarsPlayer);
                if (!currentData.getBuyable().isAllowed() || !Objects.equals(currentData.getItem(), data.getItem())) {
                    setup(player);
                    bedwarsPlayer.sendMessage(currentData.getBuyable().getChat());
                    ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_ENDERMEN_TELEPORT, 0.5f, 1f);
                    return;
                }

                int missing;
                if ((missing = removeFromInventory(e.getWhoClicked().getInventory(), new ItemStack(currentData.getResource().getMaterial()), currentData.getCost(mode))) != 0) {
                    setup(player);
                    ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.ENTITY_ENDERMEN_TELEPORT, 0.5f, 1f);
                    e.getWhoClicked().sendMessage(ChatColor.RED + "You don't have enough " + data.getResource().getNamePlural() + "! Need " + missing + " more!");
                    return;
                }

                BedwarsPlayerBuyItemEvent event = new BedwarsPlayerBuyItemEvent(i);
                EventSubscriptions.instance.publish(event);

                if (currentData.getBuyCallback() != null) currentData.getBuyCallback().run();
                ((Player) e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(), Sound.BLOCK_NOTE_PLING, 0.8f, 2.0f);
                e.getWhoClicked().sendMessage(ChatColor.GREEN + "You purchased " + ChatColor.GOLD + data.getName());
                open(e.getWhoClicked());
            }));
        });

        fillRect(2, 1, 4, 7, elementList); //TODO give fillRect an alignment option (CENTER, LEFT, RIGHT)

        setElement(53, new MenuElement(new ItemBuilder(Material.BLAZE_POWDER)
                .setName("&aHotbar Manager")
                .addLore(
                        "&7Edit preferred slots for your",
                        "&7items per category.",
                        "",
                        "&eClick to edit!"
                )
                .build()
        ).setClickHandler(ev -> new MenuEditHotbar(game, this).open(ev.getWhoClicked())));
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
