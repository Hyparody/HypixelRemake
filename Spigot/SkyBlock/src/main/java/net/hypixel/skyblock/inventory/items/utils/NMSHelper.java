package net.hypixel.skyblock.inventory.items.utils;

import net.minecraft.server.v1_12_R1.NBTTagList;
import net.minecraft.server.v1_12_R1.NBTTagString;

import java.util.List;

public class NMSHelper {
    public static NBTTagList stringList(List<String> strs) {
        NBTTagList ret = new NBTTagList();
        for (String str : strs) {
            ret.add(new NBTTagString(str));
        }
        return ret;
    }
}
