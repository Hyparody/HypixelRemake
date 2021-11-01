package net.hypixel.gamemanager.map.creator;

import lombok.Getter;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapFile;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.chat.components.Component;
import net.ultragrav.chat.converters.JsonMetaConverter;
import net.ultragrav.chat.converters.LegacyConverter;
import net.ultragrav.nbt.wrapper.TagCompound;
import net.ultragrav.nbt.wrapper.TagString;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.utils.IntVector3D;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

@Getter
public class MapCreator {
    private IntVector3D origin;
    private Schematic schem;

    private List<MapDataPoint> dataPoints;

    public MapCreator(Schematic schem) {
        this.schem = schem;
        this.dataPoints = new ArrayList<>();

        for (int x = 0; x < schem.getDimensions().getX(); x++) {
            for (int y = 0; y < schem.getDimensions().getY() - 1; y++) {
                for (int z = 0; z < schem.getDimensions().getZ(); z++) {
                    if (schem.getBlockAt(x, y, z) != 19) continue;
                    int block = schem.getBlockAt(x, y + 1, z);
                    int id = block & 0xFFF;
                    int data1 = block >>> 12;
                    if (id != 63) continue;

                    TagCompound compound = schem.getTiles().get(new IntVector3D(x, y + 1, z));
                    String[] lines = new String[4];
                    for (int i = 0; i < 4; i++) {
                        lines[i] = formatJson(((TagString) compound.getData().get("Text" + (i + 1))).getData());
                    }

                    schem.setBlockAt(x, y, z, 0);
                    schem.setBlockAt(x, y + 1, z, 0);
                    schem.getTiles().remove(new IntVector3D(x, y + 1, z));

                    IntVector3D pos = new IntVector3D(x, y, z);
                    dataPoints.add(new MapDataPoint(pos, data1, lines));
                    if ("origin".equals(lines[0])) {
                        this.origin = pos;
                        schem.setOrigin(pos);
                    }
                }
            }
        }
        dataPoints.forEach(point -> {
            point.pos = point.pos.subtract(origin);
        });
        if (origin == null) throw new IllegalArgumentException("Schematic did not contain origin");
    }

    public MapFile toMapFile(String name) {
        return new MapFile(name, schem, dataPoints);
    }

    public <T extends MapData> T toMapData(BiFunction<Schematic, List<MapDataPoint>, T> converter) {
        return converter.apply(schem, dataPoints);
    }

    private static String formatJson(String in) {
        try {
            JsonMeta json = JsonMeta.fromJson(in);
            Component chat = JsonMetaConverter.INSTANCE.convert(json);
            return LegacyConverter.AMPERSAND.convert(chat);
        } catch(Exception e) {
            System.out.println("Error converting sign json for input: " + in);
            e.printStackTrace();
            return in;
        }
    }
}
