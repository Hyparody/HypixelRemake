package net.hypixel.bedwars.map;

import lombok.*;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapDataPoint;
import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.util.serialization.SerializationUtils;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class BedwarsMapData extends MapData {
    private Map<TeamColor, TeamMapData> teamInfos = new HashMap<>();
    private List<AbstractGenerator<?>> loadedGens = new ArrayList<>();

    private static final int SCHEMA_VERSION = 1;

    public BedwarsMapData(String name, Schematic schematic) {
        super(name, schematic);
    }

    public BedwarsMapData() {
    }

    @Override
    protected void load(Meta meta) {
        loadedGens = meta.get(DataPoint.GENERATOR);
        teamInfos = meta.get(DataPoint.TEAM_INFO_MAP);
    }

    @Override
    protected void save(Meta meta) {
        meta.set(DataPoint.GENERATOR, loadedGens);
        meta.set(DataPoint.TEAM_INFO_MAP, teamInfos);
    }

    @Override
    protected void initWorld(World world) {
        teamInfos.values().forEach(v -> v.initWorld(world));
        loadedGens.forEach(g -> g.initWorld(world));
    }


    private static class DataPoint {
        public static final String TEAM_INFO_MAP = "team.info.map",
                GENERATOR = "gen";
    }

    @Getter
    @AllArgsConstructor
    public enum GeneratorType {
        IRON(Material.IRON_INGOT, null),
        GOLD(Material.GOLD_INGOT, null),
        DIAMOND(Material.DIAMOND, Material.DIAMOND_BLOCK),
        EMERALD(Material.EMERALD, Material.EMERALD_BLOCK);

        private final Material generate;
        private final Material armorStandDisplay;

    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeamMapData implements GravSerializable, MapDataPoint {
        private Location spawnPoint;
        private Location itemShop;
        private Location teamShop;
        private Location bed;
        private BlockFace bedDirection;

        @Override
        public void serialize(GravSerializer serializer) {
            SerializationUtils.serializeLocation(serializer, spawnPoint);
            SerializationUtils.serializeLocation(serializer, itemShop);
            SerializationUtils.serializeLocation(serializer, teamShop);
            SerializationUtils.serializeLocation(serializer, bed);
            serializer.writeObject(bedDirection);
        }

        public static TeamMapData deserialize(GravSerializer serializer) {
            TeamMapData data = new TeamMapData();
            data.spawnPoint = SerializationUtils.deserializeLocation(serializer);
            data.itemShop = SerializationUtils.deserializeLocation(serializer);
            data.teamShop = SerializationUtils.deserializeLocation(serializer);
            data.bed = SerializationUtils.deserializeLocation(serializer);
            data.bedDirection = serializer.readObject();
            return data;
        }

        @Override
        public void initWorld(World world) {
            spawnPoint.setWorld(world);
            itemShop.setWorld(world);
            teamShop.setWorld(world);
            bed.setWorld(world);
        }
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeamGeneratorData extends AbstractGeneratorData {
        private TeamColor team;
        private List<GeneratorData> subGens = new ArrayList<>();

        @Override
        public void serialize(GravSerializer serializer) {
            Location location = getLocation();
            serializer.writeObject(team);
            SerializationUtils.serializeLocation(serializer, location);
            serializer.writeObject(subGens);
        }

        public static TeamGeneratorData deserialize(GravSerializer serializer) {
            TeamGeneratorData data = new TeamGeneratorData();
            data.team = serializer.readObject();
            data.location = SerializationUtils.deserializeLocation(serializer);
            data.subGens = serializer.readObject();
            return data;
        }
    }


    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeneratorData extends AbstractGeneratorData {
        private GeneratorType type;
        private int spawnDelay;

        public void generate() {
            getLocation().getWorld().dropItem(getLocation().clone().add(0.5, 0, 0.5), new ItemStack(getType().getGenerate()));
        }

        @Override
        public void serialize(GravSerializer serializer) {
            SerializationUtils.serializeLocation(serializer, location);
            serializer.writeObject(type);
            serializer.writeInt(spawnDelay);
        }

        public static GeneratorData deserialize(GravSerializer serializer) {
            GeneratorData data = new GeneratorData();
            data.location = SerializationUtils.deserializeLocation(serializer);
            data.type = serializer.readObject();
            data.spawnDelay = serializer.readInt();
            return data;
        }
    }

    public static class Generator extends AbstractGenerator<GeneratorData> {

        private int ticker = 0;
        private WeakReference<ArmorStand> stand = new WeakReference<>(null);

        public Generator(GeneratorData data) {
            super(data);
        }

        @Override
        public void update() {
            ticker++;
            if(ticker % getData().getSpawnDelay() == 0) {
                getData().generate();
            }

            double speed = 0.05D;

            double rot = ticker * speed;
            rot = Math.sin(rot);
            ArmorStand s = stand.get();
            if(s != null) {
                Location loc = getData().getLocation().clone().add(0.5, 2.8 + (Math.sin(speed * ticker)) * 0.5, 0.5);
                loc.setYaw((float) (rot * 360D));
                s.teleport(loc, PlayerTeleportEvent.TeleportCause.COMMAND);
                s.setBasePlate(false);
            }
        }

        public void createStand() {
            despawnStand();
            ArmorStand s = (ArmorStand) getData().getLocation().getWorld().spawnEntity(getData().getLocation().clone().add(0.5, 2.8, 0.5), EntityType.ARMOR_STAND);
            stand = new WeakReference<>(s);
            s.setMarker(true);
            s.setGravity(false);
            s.setVisible(false);
            s.setInvulnerable(true);
            s.setHelmet(new ItemStack(getData().getType().getArmorStandDisplay()));
        }

        public void despawnStand() {
            ArmorStand entity = stand.get();
            if(entity != null) entity.remove();
        }

        @Override
        public void serialize(GravSerializer serializer) {
            getData().serialize(serializer);
        }

        public static Generator deserialize(GravSerializer serializer) {
            return new Generator(GeneratorData.deserialize(serializer));
        }
    }

    public static class TeamGenerator extends AbstractGenerator<TeamGeneratorData> {

        public int ticker = 0;

        public TeamGenerator(TeamGeneratorData data) {
            super(data);
        }


        @Override
        public void update() {
            ticker++;
            for (GeneratorData g : getData().getSubGens()) {
                if (ticker % g.getSpawnDelay() == 0) {
                    g.setLocation(getData().getLocation());
                    g.generate();
                }
            }
        }

        @Override
        public void serialize(GravSerializer serializer) {
            getData().serialize(serializer);
        }

        public static TeamGenerator deserialize(GravSerializer serializer) {
            return new TeamGenerator(TeamGeneratorData.deserialize(serializer));
        }
    }

    @RequiredArgsConstructor
    @Getter
    public abstract static class AbstractGenerator<T extends AbstractGeneratorData> implements GravSerializable, MapDataPoint {
        private final T data;

        /**
         * Called once per tick
         */
        public abstract void update();

        @Override
        public void initWorld(World world) {
            data.getLocation().setWorld(world);
        }
    }
}
