package net.hypixel.util.items;

import com.google.common.collect.Lists;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.List;

public class ItemBuilder {
    private ItemStack item;

    public ItemBuilder(Material m) {
        if (m == null) {
            this.item = null;
            return;
        }
        this.item = new ItemStack(m);
    }

    public ItemBuilder(Material m, int amount) {
        if (m == null) {
            this.item = null;
            return;
        }
        this.item = new ItemStack(m, amount);
    }

    public ItemBuilder(Material m, int amount, int data) {
        this(m, amount, (byte) data);
    }

    public ItemBuilder(Material m, int amount, byte data) {
        if (m == null) {
            this.item = null;
            return;
        }
        this.item = new ItemStack(m, amount, data);
    }

    public ItemBuilder setDurability(short val) {
        this.item.setDurability(val);
        return this;
    }

    public ItemBuilder setDurabilityLeft(short val) {
        this.item.setDurability((short) (this.item.getType().getMaxDurability() - val + 1));
        return this;
    }

    public ArrayList<String> getLore() {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore() != null ? meta.getLore() : new ArrayList<>();
        return Lists.newArrayList(lore);
    }

    public String getName() {
        String name = item.getItemMeta().getDisplayName();
        if (name == null) {
            return "";
        }
        return name;
    }

    public ItemBuilder setupAsSkull(OfflinePlayer owner) {
        this.setType(Material.SKULL_ITEM);
        this.setDurability((short) 3);
        this.setSkullOwner(owner);
        /*ArrayList<String> lore = this.getLore();
        String name = this.getName();
        this.item = new ItemStack(Material.SKULL_ITEM, 1, (byte) 3);
        this.setSkullOwner(owner);
        this.setName(name);
        lore.forEach(this::addLore);*/
        return this;
    }

    public ItemBuilder setType(Material material) {
        this.item.setType(material);
        return this;
    }

    public ItemBuilder setItemMeta(ItemMeta meta) {
        this.item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder addItemFlags(ItemFlag... flags) {
        ItemMeta meta = this.item.getItemMeta();
        meta.addItemFlags(flags);
        this.item.setItemMeta(meta);
        return this;
    }

    public ItemMeta getItemMeta() {
        return this.item.getItemMeta();
    }

    /**
     * Sets the unbreakable flag on the item.
     *
     * @param bool True to set the unbreakable flag, false to remove it.
     */
    public ItemBuilder setUnbreakable(boolean bool) {
        ItemMeta meta = this.item.getItemMeta();
        meta.setUnbreakable(bool);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        this.item.setItemMeta(meta);
        return this;
    }

    /**
     * Sets the owner of a skull item.
     *
     * @param owner The owner of the skull.
     */
    public ItemBuilder setSkullOwner(OfflinePlayer owner) {
        ItemMeta meta = this.item.getItemMeta();
        if (meta instanceof SkullMeta) {
            ((SkullMeta) meta).setOwningPlayer(owner);
            this.item.setItemMeta(meta);
        }
        return this;
    }

    /**
     * Creates a new ItemBuilder with the given ItemStack.
     *
     * @param item The ItemStack to build from.
     */
    public ItemBuilder(ItemStack item) {
        this.item = item.clone();
    }

    /**
     * Sets the amount of the item.
     *
     * @param amount The amount to set the item to.
     */
    public ItemBuilder setAmount(int amount) {
        item.setAmount(amount);
        return this;
    }

    /**
     * Adds a line of lore to the item.
     *
     * @param s The line of lore to add.
     */
    public ItemBuilder addLore(String s) {
        if (s == null) return this;
        return addLore(s, true);
    }

    /**
     * Adds a line of lore to the item.
     *
     * @param s The lines of lore to add.
     */
    public ItemBuilder addLore(String... s) {
        if (s == null) return this;
        for (String str : s) {
            addLore(str);
        }
        return this;
    }

    /**
     * Adds a line of lore to the item.
     *
     * @param s The lines of lore to add.
     */
    public ItemBuilder addLore(List<String> s) {
        if (s == null) return this;
        for (String str : s) {
            addLore(str);
        }
        return this;
    }

    public ItemBuilder setBasePotionEffect(PotionData eff) {
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        meta.setBasePotionData(eff);
        item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder addPotionEffect(PotionEffect eff) {
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        meta.addCustomEffect(eff, true);
        item.setItemMeta(meta);
        return this;
    }

    /**
     * Adds a line of lore to the item.
     *
     * @param s                The line of lore to add.
     * @param translateColours True to translate colour codes, false to not.
     */
    public ItemBuilder addLore(String s, boolean translateColours) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null)
            return this;
        List<String> lore = meta.getLore() != null ? meta.getLore() : new ArrayList<>();
        lore.add(translateColours ? ChatColor.translateAlternateColorCodes('&', s) : s);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return this;
    }

    /**
     * Adds a line of lore to the item.
     *
     * @param index The index to add the line of lore at.
     * @param s     The line of lore to add.
     */
    public ItemBuilder addLore(int index, String s) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null)
            return this;
        List<String> lore = meta.getLore() != null ? meta.getLore() : new ArrayList<>();
        lore.add(index, ChatColor.translateAlternateColorCodes('&', s));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return this;
    }

    /**
     * Removes the lore from the item.
     *
     * @param lore      The lore to remove.
     * @param removeAll Whether to remove all instances of the lore.
     */
    public ItemBuilder removeLore(String lore, boolean removeAll) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore1 = meta.getLore() != null ? meta.getLore() : new ArrayList<>();
        while (lore1.contains(ChatColor.translateAlternateColorCodes('&', lore))) {
            lore1.remove(ChatColor.translateAlternateColorCodes('&', lore));
            if (!removeAll) {
                break;
            }
        }
        meta.setLore(lore1);
        item.setItemMeta(meta);
        return this;
    }

    /**
     * Clears the lore from the item.
     */
    public ItemBuilder clearLore() {
        ItemMeta meta = item.getItemMeta();
        meta.setLore(new ArrayList<>());
        item.setItemMeta(meta);
        return this;
    }

    /**
     * Adds a new NBT tag to the item.
     *
     * @param key   The key of the tag.
     * @param value The value of the tag.
     */
    public ItemBuilder addNBT(String key, String value) {
        item = NBTUtils.setString(item, key, value);
        return this;
    }

    /**
     * Adds a new NBT tag to the item.
     *
     * @param key   The key of the tag.
     * @param value The value of the tag.
     */
    public ItemBuilder addNBT(String key, double value) {
        item = NBTUtils.setDouble(item, key, value);
        return this;
    }

    /**
     * Adds a new NBT tag to the item.
     *
     * @param key   The key of the tag.
     * @param value The value of the tag.
     */
    public ItemBuilder addNBT(String key, int value) {
        item = NBTUtils.setInt(item, key, value);
        return this;
    }

    public ItemBuilder addEnchantment(Enchantment enchantment, int level) {
        if (level == 0) return removeEnchantment(enchantment);
        this.item.addUnsafeEnchantment(enchantment, level);
        return this;
    }

    public ItemBuilder removeEnchantment(Enchantment enchantment) {
        this.item.removeEnchantment(enchantment);
        return this;
    }

    public ItemBuilder setLeatherColour(int color) {
        if (/*!this.item.hasItemMeta() || */!(this.item.getItemMeta() instanceof LeatherArmorMeta)) {
            return this;
        }

        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();

        meta.setColor(Color.fromRGB(color));
        this.item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder setLore(int i, String s) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore() != null ? meta.getLore() : new ArrayList<>();
        while (lore.size() <= i) {
            lore.add("");
        }
        lore.set(i, ChatColor.translateAlternateColorCodes('&', s));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder setName(String s) {
        if (s == null) return this;
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', s));
        item.setItemMeta(meta);
        return this;
    }

    public ItemStack build() {
        return this.item;
    }
}
