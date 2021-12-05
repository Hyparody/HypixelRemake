package net.hypixel.bedwars.shop;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.shop.menus.MenuShop;
import net.hypixel.gamemanager.hologram.HologramVirtual;
import net.hypixel.npc.NPC;
import net.hypixel.npc.NPCManager;
import net.hypixel.npc.entity.impl.NPCVillager;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Location;
import org.bukkit.entity.Villager;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

//1 per team
@Getter
public class BedwarsShop {

    private Bedwars game;

    private List<Section> sectionList = new ArrayList<>();

    private NPC npc;

    public BedwarsShop(Bedwars game) {
        this.game = game;

        this.npc = NPCManager.createNPC(NPCVillager.class);
        this.npc.onInteractCancel(pl -> {
            BedwarsPlayer bedwarsPlayer = game.getPlayerManager().getPlayer(pl);
            if (bedwarsPlayer == null)
                return true;
            if (bedwarsPlayer.getState() != BedwarsPlayer.PlayerState.PLAYING)
                return true;
            MenuShop menu = new MenuShop(game, this);
            menu.open(pl);
            return true;
        });

        for (int i = 0; i < ShopCategory.values().length; i++) {
            ShopCategory category = ShopCategory.values()[i];
            if (category.getElements().length == 0) continue;
            Section section = new Section(category.getDisplay());
            section.itemList.addAll(Arrays.asList(category.getElements()));
            addSection(section);
        }
    }

    public void addSection(Section section) {
        sectionList.add(section);
    }

    public Section getDefaultSection() {
        if (sectionList.size() == 0) {
            throw new IllegalStateException("BedwarsShop has no sections!");
        }
        return sectionList.get(0); // TODO: Quick buy section
    }

    /**
     * Creates the entities associated with the shop
     */
    public void createEntity(Location location) {
        despawnEntity();

        this.npc.spawn(location);
        HologramVirtual holo = this.npc.createHologram();
        holo.addLine("&e&lRIGHT CLICK");
        holo.addLine("&bITEM SHOP");
    }

    /**
     * Destroys the entities associated with the shop
     */
    public void despawnEntity() {
        if (this.npc != null)
            this.npc.destroy();
    }

    public static void main(String[] args) {
        int i = -13;
        int i1 = -17;
        i1 = i1 >> 4;
        i = i >> 4;
        System.out.println(i + " " + i1);
    }

    @Getter
    public static class Section {
        @Setter
        private ItemStack display;
        private List<ShopElement> itemList = new ArrayList<>();

        public Section(ItemStack display) {
            this.display = display;
        }

        public void addItem(ShopElement item) {
            this.itemList.add(item);
        }
    }
}
