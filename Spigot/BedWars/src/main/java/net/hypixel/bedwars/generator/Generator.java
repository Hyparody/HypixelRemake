package net.hypixel.bedwars.generator;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.event.BedwarsGeneratorSpawnItemEvent;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.util.entity.EntityRef;
import net.hypixel.util.events.EventSubscriptions;
import net.ultragrav.serializer.GravSerializer;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftArmorStand;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

public class Generator extends AbstractGenerator<BedwarsMapData.GeneratorData> {

    private int ticker = 0;
    private EntityRef<ArmorStand> stand = new EntityRef<>(null);

    public Generator(Bedwars game, BedwarsMapData.GeneratorData data) {
        super(game, data);
    }

    @Override
    public void update() {
        ticker++;
        if (ticker % getData().getSpawnDelay() == 0) {

            BedwarsGeneratorSpawnItemEvent event = new BedwarsGeneratorSpawnItemEvent(this);
            EventSubscriptions.instance.call(event);

            getData().generate(getGenerationLocation());
        }

        double speed = 2 * Math.PI / 120;

        double rot = ticker * speed;
        rot = Math.sin(rot);
        ArmorStand s = stand.get();
        if (s != null) {
            Location loc = getGenerationLocation().add(0.5, 1.75 + (Math.sin(speed * ticker)) * 0.25, 0.5);
            loc.setYaw((float) (rot * 180D * 1.5));
            ((CraftArmorStand) s).getHandle().setLocation(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
        }
    }

    /**
     * Create the armor stands for this generator
     */
    public void createStand() {
        despawnStand();
        ArmorStand s = (ArmorStand) getGame().getMapManager().getWorld().getBukkitWorld().spawnEntity(getGenerationLocation().add(0.5, 1.75, 0.5), EntityType.ARMOR_STAND);
        stand = new EntityRef<>(s);
        s.setMarker(true);
        s.setGravity(false);
        s.setVisible(false);
        s.setInvulnerable(true);
        s.setHelmet(new ItemStack(getData().getType().getArmorStandDisplay()));
    }

    /**
     * Destroy the armor stands for this generator
     */
    public void despawnStand() {
        ArmorStand entity = stand.get();
        if (entity != null) entity.remove();
    }

    @Override
    public void serialize(GravSerializer serializer) {
        getData().serialize(serializer);
    }

    public static Generator deserialize(GravSerializer serializer, Bedwars game) {
        return new Generator(game, BedwarsMapData.GeneratorData.deserialize(serializer));
    }
}
