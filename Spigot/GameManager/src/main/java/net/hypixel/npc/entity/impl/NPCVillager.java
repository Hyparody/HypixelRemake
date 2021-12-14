package net.hypixel.npc.entity.impl;

import net.hypixel.npc.NPC;
import net.hypixel.npc.entity.NPCEntity;
import org.bukkit.Location;
import org.bukkit.entity.Villager;

import java.util.UUID;

public class NPCVillager extends NPCEntity {
    private Villager villager;

    public NPCVillager(NPC parent) {
        super(parent);
    }

    @Override
    public void spawn(Location location) {
        this.villager = location.getWorld().spawn(location, Villager.class);
        parent.setId(this.villager.getUniqueId());

        this.villager.setAI(false);
        this.villager.setSilent(true);
        this.villager.setInvulnerable(true);
    }

    @Override
    public void destroy() {
        if (this.villager == null) return;
        this.villager.remove();
    }

    @Override
    public void teleport(Location location) {
        if (this.villager == null) return;
        this.villager.teleport(location);
    }

    @Override
    public Location getLocation() {
        if (this.villager == null) return null;
        return this.villager.getLocation();
    }

    @Override
    public Location getEyeLocation() {
        if (this.villager == null) return null;
        return this.villager.getEyeLocation();
    }

    @Override
    public boolean isThis(UUID id) {
        if (this.villager == null) return false;
        return this.villager.getUniqueId().equals(id);
    }
}