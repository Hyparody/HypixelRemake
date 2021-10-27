package net.hypixel.bedwars.shop;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.shop.menus.MenuShop;
import net.hypixel.util.entity.EntityRef;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.*;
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

    private EntityRef<Villager> entity = new EntityRef<>(null);
    private EntityRef<ArmorStand> entity2 = new EntityRef<>(null);

    public BedwarsShop(Bedwars game) {
        this.game = game;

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
        EventSubscriptions.instance.subscribe(this);
        despawnEntity();
        Villager v;
        entity = new EntityRef<>((v = (Villager) location.getWorld().spawnEntity(location, EntityType.VILLAGER)));
        v.setAI(false);
        v.setInvulnerable(true);
        v.setCustomNameVisible(true);
        v.setProfession(Villager.Profession.BLACKSMITH);
        v.setCustomName(ChatColor.YELLOW + "" + ChatColor.BOLD + "RIGHT CLICK");
        v.setCollidable(false);
        v.setSilent(true);

        ArmorStand stand;
        entity2 = new EntityRef<>((stand = (ArmorStand) location.getWorld().spawnEntity(location.add(0, 2.3, 0), EntityType.ARMOR_STAND)));
        stand.setVisible(false);
        stand.setMarker(true);
        stand.setGravity(false);
        stand.setCustomNameVisible(true);
        stand.setCustomName(ChatColor.AQUA + "ITEM SHOP");
    }

    /**
     * Destroys the entities associated with the shop
     */
    public void despawnEntity() {
        Entity e = entity.get();
        if (e != null)
            e.remove();
        e = entity2.get();
        if(e != null)
            e.remove();
    }

    public static void main(String[] args) {
        int i = -13;
        int i1 = -17;
        i1 = i1 >> 4;
        i = i >> 4;
        System.out.println(i + " " + i1);
    }

    @EventSubscription
    private void onClick(PlayerInteractEntityEvent event) {
        Villager v = entity.get();
        if (v == null)
            return;
        if (event.getRightClicked().getUniqueId().equals(v.getUniqueId())) {
            event.setCancelled(true);
            Player player = event.getPlayer();
            BedwarsPlayer bedwarsPlayer = game.getPlayerManager().getPlayer(player);
            if(bedwarsPlayer == null)
                return;
            if(bedwarsPlayer.getState() != BedwarsPlayer.PlayerState.PLAYING)
                return;
            MenuShop menu = new MenuShop(game, this);
            menu.open(event.getPlayer());
        }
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
