package net.hypixel.npc.entity.impl;

import com.mojang.authlib.GameProfile;
import net.hypixel.npc.NPC;
import net.hypixel.npc.entity.NPCEntity;
import net.minecraft.server.v1_12_R1.EntityHuman;
import net.minecraft.server.v1_12_R1.EntityPlayer;
import net.minecraft.server.v1_12_R1.PlayerInteractManager;
import net.minecraft.server.v1_12_R1.WorldServer;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;

import java.util.UUID;

public class NPCHuman extends NPCEntity {
    public NPCHuman(NPC parent) {
        super(parent);
    }

    @Override
    public void spawn(Location loc) {
        final WorldServer nmsWorld = ((CraftWorld) loc.getWorld()).getHandle();

        UUID uuid = parent.getId();
        if (uuid.version() == 4) { // clear version
            long msb = uuid.getMostSignificantBits();
            msb &= ~0x0000000000004000L;
            msb |= 0x0000000000002000L;
            uuid = new UUID(msb, uuid.getLeastSignificantBits());
        }

        final GameProfile profile = new GameProfile(uuid, "[NPC] TEST"); // TODO: Change name

        final EntityPlayer handle = new EntityPlayer(
                nmsWorld.getServer().getServer(),
                nmsWorld,
                profile,
                new PlayerInteractManager(nmsWorld));


    }

    @Override
    public boolean isThis(UUID id) {
        return false;
    }
}
