package net.hypixel.util.items;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class InvUtils {

    public static int[] count(HumanEntity player, ItemStack... stacks) {
        int[] arr = new int[stacks.length];
        ItemStack[] contents = player.getInventory().getStorageContents();
        for (ItemStack content : contents) {
            for (int i = 0; i < arr.length; i++) {
                if(content == null ? stacks[i] == null : content.isSimilar(stacks[i])) {
                    arr[i] += content == null ? 1 : content.getAmount();
                }
            }
        }
        return arr;
    }

    public static boolean isFull(Player player) {
        Inventory inv = player.getInventory();
        return inv.firstEmpty() == -1;
    }

    public static boolean invCanHold(HumanEntity player, ItemStack item) {
        if (item == null) {
            return true;
        }
        return invCanHold(player, item, item.getAmount());
    }

    public static boolean invCanHold(HumanEntity player, ItemStack item, int count) {
        if (count == 0) return true;
        Inventory inv = player.getInventory();
        int freeSlots = 0;
        int st = item.getMaxStackSize();
        ItemStack[] contents = inv.getStorageContents();
        for (int i = 0; i < contents.length; i++) {
            if (contents[i] == null || contents[i].getType() == Material.AIR) {
                freeSlots += st;
            } else if (contents[i].isSimilar(item)) {
                freeSlots = st - contents[i].getAmount();
            }
            if (freeSlots >= count) return true;
        }
        return freeSlots >= count;
    }

    public static boolean invCanHoldPartial(Player player, ItemStack item) {
        Inventory inv = player.getInventory();
        int freeSlots = 0;
        ItemStack[] contents = inv.getContents();
        for (int i = 0; i < 36; i++) {
            if (contents[i] == null) {
                freeSlots += item.getMaxStackSize();
                continue;
            }
            if (contents[i].isSimilar(item)) {
                freeSlots = item.getMaxStackSize() - contents[i].getAmount();
            }
        }
        return freeSlots > 0;
    }

    public static int giveItems(ItemStack item, HumanEntity player, int amount) {
        int remAm = amount;
        int st = item.getMaxStackSize();

        ItemStack fullStack = item.clone();
        fullStack.setAmount(st);

        ItemStack leftOver = fullStack.clone();

        ItemStack[] contents = player.getInventory().getStorageContents();
        for (int i = 0; i < contents.length; i++) {
            if (remAm == 0)
                break;
            if (contents[i] == null)
                continue;
            if (contents[i].isSimilar(item)) {
                int toAdd = Math.max(Math.min(remAm, st - contents[i].getAmount()), 0);
                contents[i].setAmount(contents[i].getAmount() + toAdd);
                remAm -= toAdd;
            }
        }
        for (int i = 0; i < contents.length; i++) {
            if (remAm == 0)
                break;
            if (contents[i] == null) {
                if (remAm >= st) {
                    contents[i] = fullStack;
                    remAm -= st;
                } else {
                    leftOver.setAmount(remAm);
                    contents[i] = leftOver;
                    remAm = 0;
                    break;
                }
            }
        }

        player.getInventory().setStorageContents(contents);

        return remAm;
    }

    public static int getMaxAmount(HumanEntity player, ItemStack item) {
        int amTot = 0;
        int st = item.getMaxStackSize();

        ItemStack[] contents = player.getInventory().getStorageContents();
        for (int i = 0; i < contents.length; i++) {
            if (contents[i] == null) {
                amTot += st;
            }
            if (contents[i].isSimilar(item)) {
                amTot += Math.max(0, st - contents[i].getAmount());
            }
        }

        return amTot;
    }

    public static List<ItemStack> stackify(ItemStack item, int amount) {
        List<ItemStack> ret = new ArrayList<>();

        if (item == null) {
            return ret;
        }
        int st = item.getMaxStackSize();
        ItemStack stack = item.clone();
        stack.setAmount(st);

        while (amount > st) {
            ret.add(stack);
            amount -= st;
        }

        if (amount > 0) {
            ItemStack rem = item.clone();
            rem.setAmount(amount);
            ret.add(rem);
        }

        return ret;
    }

    public static List<ItemStack> addItems(HumanEntity player, List<ItemStack> items) {
        List<ItemStack> remaining = new ArrayList<>();

        ItemStack[] contents = player.getInventory().getStorageContents();
        for (ItemStack item : items) {
            if (item == null)
                continue;
            int remAm = item.getAmount();
            int st = item.getMaxStackSize();
            ItemStack stack = item.clone();
            stack.setAmount(st);
            for (int i = 0; i < contents.length; i++) {
                if (remAm == 0)
                    break;
                if (contents[i] == null)
                    continue;
                if (contents[i].isSimilar(item)) {
                    int toAdd = Math.max(Math.min(remAm, st - contents[i].getAmount()), 0);
                    contents[i].setAmount(contents[i].getAmount() + toAdd);
                    remAm -= toAdd;
                }
            }
            for (int i = 0; i < contents.length; i++) {
                if (remAm == 0)
                    break;
                if (contents[i] == null) {
                    if (remAm >= st) {
                        contents[i] = stack;
                        remAm -= st;
                    } else {
                        ItemStack it = item.clone();
                        it.setAmount(remAm);
                        contents[i] = it;
                        remAm = 0;
                    }
                }
            }
            if (remAm > 0) {
                ItemStack r = item.clone();
                r.setAmount(remAm);
                remaining.add(r);
            }
        }

        player.getInventory().setStorageContents(contents);
        return remaining;
    }


    public static List<ItemStack> shrink(List<ItemStack> its) {
        List<ItemStack> ret = new ArrayList<>();

        for (ItemStack it : its) {
            int am = it.getAmount();
            for (ItemStack r : ret) {
                if (r.getAmount() < r.getMaxStackSize() && r.isSimilar(it)) {
                    int amp = r.getAmount();
                    int t = r.getMaxStackSize() - amp;
                    t = Math.min(t, am);
                    am -= t;
                    r.setAmount(amp + t);
                }
                if (am == 0) break;
            }
            if (am != 0) {
                ItemStack add = it.clone();
                add.setAmount(am);
                ret.add(add);
            }
        }

        return ret;
    }

    public static boolean replace(Player player, ItemStack prev, ItemStack item) {
        ItemStack[] contents = player.getInventory().getStorageContents();
        boolean modified = false;
        for (int i = 0; i < contents.length; i++) {
            if(prev.isSimilar(contents[i])) {
                contents[i] = item;
                modified = true;
            }
        }
        player.getInventory().setStorageContents(contents);
        return modified;
    }

    public static boolean replaceType(Player player, Material prev, ItemStack item) {
        ItemStack[] contents = player.getInventory().getStorageContents();
        boolean modified = false;
        for (int i = 0; i < contents.length; i++) {
            if(contents[i] != null && contents[i].getType() == prev) {
                contents[i] = item;
                modified = true;
            }
        }
        player.getInventory().setStorageContents(contents);
        return modified;
    }

    public static void enchantPossible(HumanEntity player, Enchantment enchant, int level) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack content = contents[i];
            if(content == null)
                continue;
            if(enchant.canEnchantItem(content)) {
                if(content.getEnchantmentLevel(enchant) < level) {
                    content.addEnchantment(enchant, level);
                }
            }
        }
    }

    public static void replaceItem(Player player, int slot, ItemStack item) {
        if (slot == -1) {
            player.getInventory().addItem(item);
            return;
        }
        ItemStack prev = player.getInventory().getItem(slot);
        if (item.isSimilar(prev)) {
            int newAm = prev.getAmount() + item.getAmount();
            if (newAm > item.getMaxStackSize()) {
                prev.setAmount(item.getMaxStackSize());
                item.setAmount(newAm - item.getMaxStackSize());
                player.getInventory().addItem(item);
            } else {
                prev.setAmount(newAm);
            }
        } else {
            player.getInventory().setItem(slot, item);
            if (prev != null)
                player.getInventory().addItem(prev);
        }
    }
}
