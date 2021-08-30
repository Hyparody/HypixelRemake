package net.hypixel.util.items;

import net.hypixel.util.TextUtils;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemUtils {

    public static Material getStained(Material material) {
        switch(material) {
            case GLASS:
                return Material.STAINED_GLASS;
            case HARD_CLAY:
                return Material.STAINED_CLAY;
            case THIN_GLASS:
                return Material.STAINED_GLASS_PANE;
            default:
                return material;
        }
    }

    public static String getNiceName(Enchantment ench) {
        switch (ench.getId()) {
            case 0:
                return "Protection";
            case 1:
                return "Fire Protection";
            case 2:
                return "Feather Falling";
            case 3:
                return "Blast Protection";
            case 4:
                return "Projectile Protection";
            case 5:
                return "Water Breathing";
            case 6:
                return "Aqua Affinity";
            case 7:
                return "Thorns";
            case 8:
                return "Depth Strider";
            case 9:
                return "Frost Walker";
            case 10:
                return "Curse of Binding";
            case 16:
                return "Sharpness";
            case 17:
                return "Smite";
            case 18:
                return "Bane of Arthropods";
            case 19:
                return "Knockback";
            case 20:
                return "Fire Aspect";
            case 21:
                return "Looting";
            case 22:
                return "Sweeping Edge";
            case 32:
                return "Efficiency";
            case 33:
                return "Silk Touch";
            case 34:
                return "Unbreaking";
            case 35:
                return "Fortune";
            case 48:
                return "Power";
            case 49:
                return "Punch";
            case 50:
                return "Flame";
            case 51:
                return "Infinity";
            case 61:
                return "Luck of the Sea";
            case 62:
                return "Lure";
            case 70:
                return "Mending";
            case 71:
                return "Curse of Vanishing";
        }
        System.out.println("You've got a fucking error 5head. git gud at coding");
        return "Unknown enchantment: " + ench.getId();
    }

    public static boolean isSword(Material mat) {
        switch (mat) {
            case WOOD_SWORD:
            case STONE_SWORD:
            case IRON_SWORD:
            case GOLD_SWORD:
            case DIAMOND_SWORD:
                return true;
            default:
                return false;
        }
    }

    public static void setName(ItemStack item, String name) {
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(TextUtils.color(name));
        item.setItemMeta(meta);
    }

    public static void updateToMatch(ItemStack target, ItemStack source) {
        target.setType(source.getType());
        target.setDurability(source.getDurability());
        target.setAmount(source.getAmount());

        target.setItemMeta(source.getItemMeta());
    }
}
