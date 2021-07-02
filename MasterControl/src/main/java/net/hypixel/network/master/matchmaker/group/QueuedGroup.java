package net.hypixel.network.master.matchmaker.group;

import java.util.List;
import java.util.UUID;

public interface QueuedGroup {
    List<UUID> getPlayers();
    int getSize();
}
