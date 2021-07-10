package net.hypixel.bedwars.map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.hypixel.bedwars.items.BedwarsResource;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapDataPoint;
import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.serialization.SerializationUtils;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Item;
import org.bukkit.util.Vector;

import java.util.*;


/**
 * Holds all data required for a bedwars map
 */
@Getter
public class BedwarsMapData extends MapData {
    /**
     * Contains any data that is team-specific
     * For example: Beds, shop NPCs
     */
    private Map<TeamColor, TeamMapData> teamInfos = new HashMap<>();
    /**
     * Contains all generators (including team generators)
     */
    private List<AbstractGeneratorData> generators = new ArrayList<>();

    /**
     * Version of the Map schema, this allows loading older maps
     * if there are version differences
     */
    private static final int SCHEMA_VERSION = 1;

    /**
     * Create a BedwarsMapData with
     * only a name and schematic
     *
     * @param name      Name of the map
     * @param schematic Schematic
     */
    public BedwarsMapData(String name, Schematic schematic) {
        super(name, schematic);
    }

    /**
     * Create a blank BedwarsMapData
     */
    public BedwarsMapData() {
    }

    /**
     * Load a BedwarsMapData from a Meta
     *
     * @param meta Meta
     */
    @Override
    protected void load(Meta meta) {
        generators = meta.get(DataPoint.GENERATOR);
        teamInfos = meta.get(DataPoint.TEAM_INFO_MAP);
    }

    /**
     * Save a BedwarsMapData to a Meta
     *
     * @param meta Meta
     */
    @Override
    protected void save(Meta meta) {
        meta.set(DataPoint.GENERATOR, generators);
        meta.set(DataPoint.TEAM_INFO_MAP, teamInfos);
    }

    /**
     * Initialize this mapdata with a world
     * and mapHeight
     * This sets the world for all locations
     *
     * @param world     World
     * @param mapHeight Map height
     */
    @Override
    protected void init(World world, int mapHeight) {
        teamInfos.values().forEach(v -> v.init(world, mapHeight));
        generators.forEach(g -> g.init(world, mapHeight));
    }

    /**
     * Names for different data points
     */
    private static class DataPoint {
        public static final String
                TEAM_INFO_MAP = "team.info.map",
                GENERATOR = "gen",
                VOID_HEIGHT = "void.height";
    }

    /**
     * The type of a generator determines the resource it generates
     */
    @Getter
    @AllArgsConstructor
    public enum GeneratorType {
        IRON(BedwarsResource.IRON, null),
        GOLD(BedwarsResource.GOLD, null),
        DIAMOND(BedwarsResource.DIAMOND, Material.DIAMOND_BLOCK),
        EMERALD(BedwarsResource.EMERALD, Material.EMERALD_BLOCK);

        private final BedwarsResource resource;
        private final Material armorStandDisplay;

        public Material getGenerate() {
            return resource.getMaterial();
        }
    }

    /**
     * Contains MapData about a specific team
     */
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
        public void init(World world, int mapHeight) {
            spawnPoint.add(0, mapHeight, 0).setWorld(world);
            itemShop.add(0, mapHeight, 0).setWorld(world);
            teamShop.add(0, mapHeight, 0).setWorld(world);
            bed.add(0, mapHeight, 0).setWorld(world);
        }
    }

    /**
     * Generator data for a team
     * Contains multiple subGens for iron, gold (and emeralds if the diamond upgrade is purchased)
     */
    @Getter
    @NoArgsConstructor
    public static class TeamGeneratorData extends AbstractGeneratorData {
        private TeamColor team;
        private List<GeneratorData> subGens = new ArrayList<>();
        private int mapHeight = 0;

        public TeamGeneratorData(TeamColor team, List<GeneratorData> subGens) {
            this.team = team;
            this.subGens = subGens;
        }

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

        @Override
        public void init(World world, int mapHeight) {
            this.mapHeight = mapHeight;
            Location loc = getLocation().add(0, mapHeight, 0);
            loc.setWorld(world);
            setLocation(loc);
        }
    }

    /**
     * Generator data
     * Generates only a single type of resource
     */
    @Getter
    @NoArgsConstructor
    public static class GeneratorData extends AbstractGeneratorData {
        private GeneratorType type;
        @Setter
        private int spawnDelay;

        public GeneratorData(GeneratorType type, int spawnDelay) {
            this.type = type;
            this.spawnDelay = spawnDelay;
        }

        public void generate(Location loc) {
            loc = loc.clone();
            if (loc.getWorld() == null)
                throw new IllegalStateException("You must set the world of the location to generate an item at!");
            Item it = loc.getWorld().dropItem(loc.add(0.5, 0, 0.5),
                    new ItemBuilder(getType().getGenerate()).addNBT("gen", UUID.randomUUID().toString()).build());
            it.setVelocity(new Vector(0, 0, 0));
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

        @Override
        public void init(World world, int mapHeight) {
            location.setWorld(world);
            location.add(0, mapHeight, 0);
        }
    }

}
