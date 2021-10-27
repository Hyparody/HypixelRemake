package net.hypixel.bedwars.generator;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.event.BedwarsGeneratorSpawnItemEvent;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.util.TextUtils;
import net.hypixel.util.entity.EntityRef;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.math.NumberUtils;
import net.ultragrav.serializer.GravSerializer;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftArmorStand;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

public class Generator extends AbstractGenerator<BedwarsMapData.GeneratorData> {

    private int ticker = 0;
    private EntityRef<ArmorStand> stand = new EntityRef<>((ArmorStand) null);

    private EntityRef<ArmorStand> timerStand = new EntityRef<>((ArmorStand) null);
    private EntityRef<ArmorStand> typeStand = new EntityRef<>((ArmorStand) null);
    private EntityRef<ArmorStand> tierStand = new EntityRef<>((ArmorStand) null);

    public static final int[] DELAY_DIAMOND = {30, 23, 12};
    public static final int[] DELAY_EMERALD = {65, 50, 35};

    public int tier = 1;

    public Generator(Bedwars game, BedwarsMapData.GeneratorData data) {
        super(game, data);
    }

    @Override
    public void update() {
        ticker++;

        if (this.getData().getType() == BedwarsMapData.GeneratorType.DIAMOND) {
            this.getData().setSpawnDelay(DELAY_DIAMOND[tier - 1] * 20);
        } else if (this.getData().getType() == BedwarsMapData.GeneratorType.EMERALD) {
            this.getData().setSpawnDelay(DELAY_EMERALD[tier - 1] * 20);
        }

        //Armor stands
        ArmorStand s = timerStand.get();
        if (s != null) {
            s.setCustomName(TextUtils.color("&eSpawns in &c" + ((getData().getSpawnDelay() - ticker % getData().getSpawnDelay()) / 20 + 1) + "&e seconds"));
        }
        s = tierStand.get();
        if (s != null) {
            String nm = "&eTier &c" + NumberUtils.toRoman(tier);
            nm = TextUtils.color(nm);
            if (!nm.equals(s.getCustomName())) {
                s.setCustomName(nm);
            }
        }
        s = typeStand.get();
        if (s != null) {
            String type = "&" + getData().getType().getResource().getColorChar() + "&l" + getData().getType().getResource().getName();
            type = TextUtils.color(type);
            if (!type.equals(s.getCustomName())) {
                s.setCustomName(type);
            }
        }

        if (ticker % getData().getSpawnDelay() == 0) {

            BedwarsGeneratorSpawnItemEvent event = new BedwarsGeneratorSpawnItemEvent(this);
            EventSubscriptions.instance.publish(event);

            getData().generate(getGenerationLocation());
        }

        double speed = 2 * Math.PI / 120;

        double rot = ticker * speed;
        rot = Math.sin(rot);
        s = stand.get();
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
        setupStand(s);
        s.setHelmet(new ItemStack(getData().getType().getArmorStandDisplay()));

        s = (ArmorStand) getGame().getMapManager().getWorld().getBukkitWorld().spawnEntity(getGenerationLocation().add(0.5, 4, 0.5), EntityType.ARMOR_STAND);
        timerStand = new EntityRef<>(s);
        setupStand(s);
        s.setCustomNameVisible(true);

        s = (ArmorStand) getGame().getMapManager().getWorld().getBukkitWorld().spawnEntity(getGenerationLocation().add(0.5, 4.3, 0.5), EntityType.ARMOR_STAND);
        typeStand = new EntityRef<>(s);
        setupStand(s);
        s.setCustomNameVisible(true);

        s = (ArmorStand) getGame().getMapManager().getWorld().getBukkitWorld().spawnEntity(getGenerationLocation().add(0.5, 4.6, 0.5), EntityType.ARMOR_STAND);
        tierStand = new EntityRef<>(s);
        setupStand(s);
        s.setCustomNameVisible(true);

    }

    private void setupStand(ArmorStand s) {
        s.setMarker(true);
        s.setGravity(false);
        s.setVisible(false);
        s.setInvulnerable(true);
    }

    /**
     * Destroy the armor stands for this generator
     */
    public void despawnStand() {
        ArmorStand entity = stand.get();
        if (entity != null) entity.remove();
        entity = typeStand.get();
        if (entity != null) entity.remove();
        entity = timerStand.get();
        if (entity != null) entity.remove();
        entity = tierStand.get();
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
