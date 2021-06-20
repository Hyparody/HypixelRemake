package net.hypixel.bedwars.commands.mapdata;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.util.collections.Pair;
import net.hypixel.util.collections.Triplet;
import net.hypixel.util.commands.HypixelCommand;
import net.ultragrav.asyncworld.AsyncWorld;
import net.ultragrav.asyncworld.SpigotAsyncWorld;
import net.ultragrav.asyncworld.nbt.TagCompound;
import net.ultragrav.asyncworld.nbt.TagString;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.command.Parameter;
import net.ultragrav.command.provider.impl.StringProvider;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.utils.CuboidRegion;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Location;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MapdataCreateCommand extends HypixelCommand<Bedwars> {
    public MapdataCreateCommand(Bedwars bedwars) {
        super(bedwars);

        addAlias("create");

        setAllowConsole(false);

        addParameter(Parameter.builder(StringProvider.getInstance()).name("name").build());
    }

    @Override
    protected void perform() {
        String mapName = getArgument(0);

        MapDataCreator cr = MapdataCommand.creator;
        Location pos1 = cr.getPos1();
        Location pos2 = cr.getPos2();
        cr.finish();

        CuboidRegion reg = new CuboidRegion(pos1, pos2);
        AsyncWorld aw = new SpigotAsyncWorld(pos1.getWorld());
        Schematic schem = new Schematic(IntVector3D.ZERO, aw, reg);

        IntVector3D origin = null;

        List<Triplet<IntVector3D, Integer, String[]>> dataPoints = new ArrayList<>();

        for (int x = 0; x < schem.getDimensions().getX(); x++) {
            for (int y = 0; y < schem.getDimensions().getY() - 1; y++) {
                for (int z = 0; z < schem.getDimensions().getZ(); z++) {
                    if (schem.getBlockAt(x, y, z) != 19) continue;
                    int block = schem.getBlockAt(x, y + 1, z);
                    int id = block & 0xFFF;
                    int data = block >>> 12;
                    if (id != 63) continue;

                    TagCompound compound = schem.getTiles().get(new IntVector3D(x, y + 1, z));
                    String[] lines = new String[4];
                    for (int i = 0; i < 4; i++) {
                        lines[0] = ((TagString) compound.getData().get("Text" + (i + 1))).getData();
                    }

                    schem.setBlockAt(x, y, z, 0);
                    schem.setBlockAt(x, y+1, z, 0);

                    IntVector3D pos = new IntVector3D(x, y, z);
                    dataPoints.add(new Triplet<>(pos, data, lines));
                    if ("origin".equals(lines[0])) {
                        if (origin != null) {
                            throw new IllegalStateException("Multiple origins placed");
                        }
                        origin = pos;
                        schem.setOrigin(pos);
                    }
                }
            }
        }

        if (origin == null) {
            throw new IllegalStateException("Origin cannot be null!");
        }

        BedwarsMapData data = new BedwarsMapData();

        data.setName(mapName);
        data.setSchematic(schem);

        for (Triplet<IntVector3D, Integer, String[]> dataPoint : dataPoints) {
            String type = dataPoint.getC()[0];
            if ("origin".equals(type)) return;
        }

        GravSerializer ser = new GravSerializer();
        data.serialize(ser);
        try {
            ser.writeToStream(new FileOutputStream(new File(getGame().getDataFolder(), "newMap.bwmap")));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
