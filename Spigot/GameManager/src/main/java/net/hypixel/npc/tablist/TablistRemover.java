package net.hypixel.npc.tablist;

import lombok.RequiredArgsConstructor;
import net.hypixel.npc.entity.impl.NPCHuman;
import net.hypixel.util.tasks.Scheduler;
import net.minecraft.server.v1_12_R1.EntityPlayer;
import net.minecraft.server.v1_12_R1.Packet;
import net.minecraft.server.v1_12_R1.PacketPlayOutPlayerInfo;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.*;

public class TablistRemover {
    private Map<UUID, TrackerEntry> pending = new HashMap<>(Bukkit.getMaxPlayers() / 2);

    public TablistRemover() {
        Scheduler.scheduleSyncRepeatingTaskT(new Sender(), 2, 2);
    }

    private TrackerEntry getEntry(Player player) {
        TrackerEntry entry = pending.get(player.getUniqueId());
        if (entry == null) {
            entry = new TrackerEntry(player);
            pending.put(player.getUniqueId(), entry);
        }

        return entry;
    }

    /**
     * Cancel packets pending to be sent to the specified player.
     *
     * @param player
     *            The player.
     */
    public void cancelPackets(Player player) {
        TrackerEntry entry = pending.remove(player.getUniqueId());
        if (entry == null)
            return;

        for (NPCHuman entity : entry.toRemove) {
            entity.getSkinTracker().notifyRemovePacketCancelled(player.getUniqueId());
        }
    }

    /**
     * Cancel packets pending to be sent to the specified player for the specified skinnable entity.
     *
     * @param player
     *            The player.
     * @param skinnable
     *            The skinnable entity.
     */
    public void cancelPackets(Player player, NPCHuman skinnable) {
        TrackerEntry entry = pending.get(player.getUniqueId());
        if (entry == null)
            return;

        if (entry.toRemove.remove(skinnable)) {
            skinnable.getSkinTracker().notifyRemovePacketCancelled(player.getUniqueId());
        }

        if (entry.toRemove.isEmpty()) {
            pending.remove(player.getUniqueId());
        }
    }

    public void sendPacket(Player player, NPCHuman entity) {
        TrackerEntry entry = getEntry(player);

        entry.toRemove.add(entity);
    }

    @RequiredArgsConstructor
    private static class TrackerEntry {
        final Player player;
        Set<NPCHuman> toRemove = new HashSet<>(25);
    }

    private class Sender implements Runnable {
        @Override
        public void run() {
            int maxPacketEntries = 15;

            Iterator<Map.Entry<UUID, TrackerEntry>> entryIterator = pending.entrySet().iterator();
            while (entryIterator.hasNext()) {
                Map.Entry<UUID, TrackerEntry> mapEntry = entryIterator.next();
                TrackerEntry entry = mapEntry.getValue();

                int listSize = Math.min(maxPacketEntries, entry.toRemove.size());
                boolean sendAll = listSize == entry.toRemove.size();

                List<NPCHuman> skinnableList = new ArrayList<NPCHuman>(listSize);

                int i = 0;
                Iterator<NPCHuman> skinIterator = entry.toRemove.iterator();
                while (skinIterator.hasNext()) {
                    if (i >= maxPacketEntries)
                        break;

                    NPCHuman skinnable = skinIterator.next();
                    skinnableList.add(skinnable);

                    skinIterator.remove();
                    i++;
                }

                if (entry.player.isOnline()) {
                    EntityPlayer[] pls = new EntityPlayer[skinnableList.size()];
                    int j = 0;
                    for (NPCHuman npc : skinnableList) {
                        pls[j++] = npc.player;
                    }
                    Packet<?> packet = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER, pls);
                    ((CraftPlayer) entry.player).getHandle().playerConnection.sendPacket(packet);
                }

                for (NPCHuman entity : skinnableList) {
                    entity.getSkinTracker().notifyRemovePacketSent(entry.player.getUniqueId());
                }

                if (sendAll) {
                    entryIterator.remove();
                }
            }
        }
    }
}
