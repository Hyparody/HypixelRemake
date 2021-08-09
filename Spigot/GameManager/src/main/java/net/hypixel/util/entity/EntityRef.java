package net.hypixel.util.entity;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;

import java.lang.ref.WeakReference;
import java.util.UUID;

public class EntityRef<T extends Entity> {
    private WeakReference<T> ref;
    private UUID id = null;

    public EntityRef(T entity) {
        ref = new WeakReference<>(entity);
        if (entity != null)
            id = entity.getUniqueId();
    }

    public EntityRef(UUID id) {
        this.id = id;
        ref = new WeakReference<>(null);
    }

    /**
     * Get the entity
     *
     * @return Entity
     */
    public T get() {
        T e = ref.get();
        return e == null ? update() : e;
    }

    /**
     * Update the
     * @return
     */
    private T update() {
        T e;
        if ((e = ref.get()) == null) {
            if (id == null)
                return null;
            Entity entity = Bukkit.getEntity(id);
            if (entity == null) return null;
            ref = new WeakReference<>((T) entity);
            return (T) entity;
        }
        return e;
    }
}
