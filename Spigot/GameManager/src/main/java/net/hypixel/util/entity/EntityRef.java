package net.hypixel.util.entity;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;

public class EntityRef<T extends Entity> {
    private T entity;

    public EntityRef(T entity) {
        this.entity = entity;
    }

    /**
     * Get the entity
     *
     * @return Entity
     */
    public T get() {
        if (entity == null) return null;
        if (entity.isValid())
            return entity;
        return entity = update();
    }

    private T update() {
        if (entity == null) return null;
        for (Entity entity1 : entity.getLocation().getChunk().getEntities()) {
            if (entity1.getUniqueId().equals(entity.getUniqueId())) {
                return (T) entity1;
            }
        }
        return (T) Bukkit.getEntity(entity.getUniqueId());
    }
}
