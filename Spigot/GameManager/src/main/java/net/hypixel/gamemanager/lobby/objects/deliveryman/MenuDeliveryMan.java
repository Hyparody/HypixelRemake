package net.hypixel.gamemanager.lobby.objects.deliveryman;

import net.hypixel.gamemanager.lobby.objects.Constants;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.ugmenus.Menu;
import net.hypixel.util.ugmenus.MenuElement;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.ItemFlag;

public class MenuDeliveryMan extends Menu {

    public MenuDeliveryMan() {
        super("&8The Delivery Man", 6);
    }

    @Override
    public void setup(HumanEntity player) {
        setElement(4, new MenuElement(new ItemBuilder(Material.RECORD_3)
                .setName("&bHytale Trailer")
                .addLore(
                        "&7Check out the trailer for the",
                        "&7new standalone game from Hypixel",
                        "&7Studios!"
                )
                .addItemFlags(ItemFlag.HIDE_POTION_EFFECTS)
                .build()
        ).setClickHandler(click -> Constants.HYTALE_TRAILER_BOOK.open(click.getWhoClicked())));
    }
}
