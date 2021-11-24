package net.hypixel.util.ugmenus;

import lombok.AllArgsConstructor;
import net.hypixel.util.items.ItemUtils;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

@AllArgsConstructor
public class ElementUpdater {
    protected MenuElement element;

    public ElementUpdater setName(String str) {
        ItemUtils.setName(element.getItem(), str);
        return this;
    }

    /**
     * Set a lore line, note the lore must already have sufficient lines for this to work
     *
     * @param line Line number
     * @param str  New text on line
     * @return {@code this}
     */
    public ElementUpdater setLoreLine(int line, String str) {
        ItemMeta meta = element.getItem().getItemMeta();
        List<String> lore = meta.getLore();
        lore.set(line, str);
        meta.setLore(lore);
        element.getItem().setItemMeta(meta);
        return this;
    }

    public ElementUpdater set(ItemStack item) {
        ItemUtils.updateToMatch(element.getItem(), item);
        return this;
    }
}
