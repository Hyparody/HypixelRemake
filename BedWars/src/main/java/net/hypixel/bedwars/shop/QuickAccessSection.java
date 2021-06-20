package net.hypixel.bedwars.shop;

import net.hypixel.bedwars.items.ShopItem;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;
import org.bukkit.inventory.ItemStack;

public class QuickAccessSection extends BedwarsShop.Section implements GravSerializable {
    public QuickAccessSection(ItemStack display) {
        super(display);
    }

    public static QuickAccessSection getDefault() {
        return new QuickAccessSection(null); //TODO
    }

    @Override
    public void serialize(GravSerializer serializer) {

        //TODO serialize display item

        int size = getItemList().size();
        for (ShopItem shopItem : getItemList()) {
            if (ShopItem.REGISTRY.getIdentifier(shopItem) != null) {
                serializer.writeString(ShopItem.REGISTRY.getIdentifier(shopItem));
            }
        }
    }

    public static QuickAccessSection deserialize(GravSerializer serializer) {
        QuickAccessSection section = new QuickAccessSection(null); //TODO deserialize display item
        int size = serializer.readInt();
        for (int i = 0; i < size; i++) {
            String identifier = serializer.readString();
            ShopItem item = ShopItem.REGISTRY.get(identifier);
            if(item != null) {
                section.addItem(item);
            }
        }
        return section;
    }
}
