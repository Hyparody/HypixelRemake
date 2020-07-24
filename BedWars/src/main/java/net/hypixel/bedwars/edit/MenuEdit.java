package net.hypixel.bedwars.edit;

import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.menus.Menu;
import net.hypixel.util.menus.MenuElement;
import org.bukkit.Material;

public class MenuEdit extends Menu {
    public MenuEdit() {
        super("Edit", 3);
        setup();
    }

    public void setup() {
        setElement(1, new MenuElement(new ItemBuilder(Material.STONE)
                .setName("§aExample item")
                .build()
        ).setClickHandler((event, info) -> {
            event.getWhoClicked().sendMessage("§cYou clicked the item! HOW DARE YOU?");
            event.getWhoClicked().damage(1000D);
        }));
    }
}
