package net.hypixel.npc;

import lombok.Getter;
import net.hypixel.gamemanager.hologram.HologramManager;
import net.hypixel.gamemanager.hologram.HologramVirtual;
import net.hypixel.npc.entity.NPCEntity;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Function;

@Getter
public class NPC {
    private UUID id = UUID.randomUUID();

    private NPCEntity entity;

    private List<Function<Player, Boolean>> interactListeners = new ArrayList<>();

    private HologramVirtual hologram = null;

    public NPC(Class<? extends NPCEntity> clazz) {
        NPCManager.instance.register(this);
        try {
            this.entity = clazz.getConstructor(NPC.class).newInstance(this);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            e.printStackTrace();
        }
    }

    public HologramVirtual createHologram() {
        if (hologram != null) return hologram; // Prevent creation of duplicate holograms
        hologram = HologramManager.instance.getVirtualHologram(this.entity.getEyeLocation().clone().add(0, 0.15, 0));
        hologram.setAddUpwards(true);
        return hologram;
    }

    public HologramVirtual getHologram() {
        return this.hologram;
    }

    public void setId(UUID id) {
        NPCManager.instance.npcMap.remove(this.id);
        this.id = id;
        NPCManager.instance.npcMap.put(this.id, this);
    }

    public void onInteract(Consumer<Player> consumer) {
        onInteractCancel(pl -> {
            consumer.accept(pl);
            return false;
        });
    }
    public void onInteractCancel(Function<Player, Boolean> interactListener) {
        this.interactListeners.add(interactListener);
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
        if (this.hologram != null) {
            this.hologram.remove();
            this.hologram = null;
        }
    }

    public void interact(PlayerInteractEntityEvent ev) {
        AtomicBoolean cancel = new AtomicBoolean(false);
        this.interactListeners.forEach(l -> {
            if (l.apply(ev.getPlayer()))
                cancel.set(true);
        });
        if (cancel.get())
            ev.setCancelled(true);
    }

    public void tick() {
        if (entity != null)
            entity.tick();
    }

}
