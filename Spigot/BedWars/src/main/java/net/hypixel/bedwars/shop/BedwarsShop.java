package net.hypixel.bedwars.shop;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

//1 per team
@Getter
public class BedwarsShop {

    private Bedwars game;

    private List<Section> sectionList = new ArrayList<>();

    private WeakReference<Villager> entity = new WeakReference<>(null);

    public BedwarsShop(Bedwars game) {
        this.game = game;
        addSection(new Section(new ItemBuilder(Material.HARD_CLAY).setName("&7Blocks").build()));

        for (ShopElement value : ShopElement.REGISTRY.asMap().values()) {
            getSectionList().get(0).addItem(value);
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

    public void createEntity(Location location) {
        EventSubscriptions.instance.subscribe(this);
        despawnEntity();
        Villager v;
        entity = new WeakReference<>((v = (Villager) location.getWorld().spawnEntity(location, EntityType.VILLAGER)));
        v.setAI(false);
        v.setInvulnerable(true);
        v.setCustomNameVisible(true);
        v.setCustomName(ChatColor.GREEN + "Items Shop");
        v.setCollidable(false);
        v.setSilent(true);
    }

    public void despawnEntity() {
        Entity e = entity.get();
        if (e != null)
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
