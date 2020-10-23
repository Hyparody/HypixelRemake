package net.hypixel.bedwars.map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import net.hypixel.gamemanager.teams.TeamColor;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class MapData implements GravSerializable {
    private String name;
    private Schematic map;
    private Map<TeamColor, TeamMapData> teamInfos;
    private List<Generator> loadedGens;

    public MapData(String name) {
        this.name = name;
        this.map = null;
        this.teamInfos = new HashMap<>();
        this.loadedGens = new ArrayList<>();
    }

    public MapData(GravSerializer serializer) {
        this.name = serializer.readString();
        this.map = serializer.readObject();
        this.teamInfos = serializer.readObject();
        this.loadedGens = serializer.readObject();
    }

    @Override
    public void serialize(GravSerializer serializer) {
        serializer.writeObject(map);
        serializer.writeObject(teamInfos);
        serializer.writeObject(loadedGens);
    }

    @Getter
    @AllArgsConstructor
    public enum GeneratorType {
        IRON(Material.IRON_INGOT),
        GOLD(Material.GOLD_INGOT),
        DIAMOND(Material.DIAMOND),
        EMERALD(Material.EMERALD);

        private final Material generate;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeamMapData {
        private Location spawnPoint;
        private Location itemShop;
        private Location teamShop;
        private Location bed;
    }

    @Getter
    public static class GeneratorData {
        private Location location;
        private GeneratorType type;
        private int spawnDelay;
    }

    @RequiredArgsConstructor
    public static class Generator {
        private final GeneratorData data;
        private int ticker = 0;

        public void update() {
            if (ticker++ > data.getSpawnDelay()) {
                ticker = 0;
                generate();
            }
        }

        public void generate() {
            data.getLocation().getWorld().dropItem(data.getLocation(), new ItemStack(data.getType().getGenerate()));
        }
    }
}
