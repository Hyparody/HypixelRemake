package net.hypixel.bedwars.shop;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.bedwars.items.ShopItem;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

//1 per team
@Getter
public class BedwarsShop {
    private List<Section> sectionList = new ArrayList<>();

    public void addSection(Section section) {
        sectionList.add(section);
    }

    public Section getDefaultSection() {
        if(sectionList.size() == 0) {
            throw new IllegalStateException("BedwarsShop has no sections!");
        }
        return sectionList.get(0);
    }

    @Getter
    public static class Section {
        @Setter
        private ItemStack display;
        private List<ShopItem> itemList = new ArrayList<>();

        public Section(ItemStack display) {
            this.display = display;
        }

        public void addItem(ShopItem item) {
            this.itemList.add(item);
        }
    }
}
