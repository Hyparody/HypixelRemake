package net.hypixel.npc;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.npc.entity.NPCEntity;
import net.hypixel.npc.entity.impl.NPCHuman;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@Getter
public class NPC {
    private NPCEntity entity;
    private UUID id = UUID.randomUUID();

    private List<Consumer<Player>> interactListeners = new ArrayList<>();

    public NPC(String name) {
        NPCManager.instance.register(this);
        entity = new NPCHuman(this, name);
    }

    public void setId(UUID id) {
        NPCManager.instance.npcMap.remove(this.id);
        this.id = id;
        NPCManager.instance.npcMap.put(this.id, this);
    }

    public void onInteract(Consumer<Player> consumer) {
        this.interactListeners.add(consumer);
    }

    /**
     * Spawns the NPC at the given location.
     *
     * @param location The location to spawn at.
     */
    public void spawn(Location location) {
        this.entity.spawn(location);
    }

    /**
     * Destroys the NPC.
     */
    public void destroy() {
        this.entity.destroy();
    }

    public void interact(PlayerInteractEntityEvent ev) {
        this.interactListeners.forEach(l -> l.accept(ev.getPlayer()));
    }

    public void tick() {
        if (entity != null)
            entity.tick();
    }

}
