package net.hypixel.bedwars.commands.mapdata;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.gamemanager.teams.TeamColor;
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
import net.ultragrav.serializer.compressors.StandardCompressor;
import net.ultragrav.serializer.util.Json;
import net.ultragrav.utils.CuboidRegion;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;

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
        MapdataCommand.creator = null;

        CuboidRegion reg = new CuboidRegion(pos1, pos2);
        AsyncWorld aw = new SpigotAsyncWorld(pos1.getWorld());
        Schematic schem = new Schematic(IntVector3D.ZERO, aw, reg);

        IntVector3D origin = null;

        List<Triplet<IntVector3D, Integer, String[]>> dataPoints = new ArrayList<>();

        List<BedwarsMapData.GeneratorData> teamSubGens = new ArrayList<>();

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
                        lines[i] = formatJson(((TagString) compound.getData().get("Text" + (i + 1))).getData());
                    }

                    schem.setBlockAt(x, y, z, 0);
                    schem.setBlockAt(x, y + 1, z, 0);
                    schem.getTiles().remove(new IntVector3D(x, y + 1, z));

                    IntVector3D pos = new IntVector3D(x, y, z);
                    dataPoints.add(new Triplet<>(pos, data, lines));
                    if ("origin".equals(lines[0])) {
                        if (origin != null) {
                            throw new IllegalStateException("Multiple origins placed");
                        }
                        origin = pos;
                        schem.setOrigin(pos);
                    }
                    if ("teamsubgen".equals(lines[0])) {
                        BedwarsMapData.GeneratorType type = BedwarsMapData.GeneratorType.valueOf(lines[1]);
                        int spawnDelay = Integer.parseInt(lines[2]);
                        teamSubGens.add(new BedwarsMapData.GeneratorData(type, spawnDelay));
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

        IntVector3D diff = origin.multiply(-1).add(0, 50, 0);

        for (Triplet<IntVector3D, Integer, String[]> dataPoint : dataPoints) {
            String type = dataPoint.getC()[0];
            if ("origin".equals(type)) continue;
            if ("gen".equals(type)) {
                BedwarsMapData.GeneratorType gentype = BedwarsMapData.GeneratorType.valueOf(dataPoint.getC()[1]);
                int genSpawnDelay = Integer.parseInt(dataPoint.getC()[2]);
                BedwarsMapData.Generator gen = new BedwarsMapData.Generator(new BedwarsMapData.GeneratorData(gentype, genSpawnDelay));
                gen.getData().setLocation(dataPoint.getA().add(diff).toBukkitVector().toLocation(null));
                data.getLoadedGens().add(gen);
            } else if ("teamgen".equals(type)) {
                TeamColor team = TeamColor.valueOf(dataPoint.getC()[1]);
                List<BedwarsMapData.GeneratorData> clonesTeamSubGens = new ArrayList<>();
                for (BedwarsMapData.GeneratorData gd : teamSubGens) {
                    clonesTeamSubGens.add(new BedwarsMapData.GeneratorData(gd.getType(), gd.getSpawnDelay()));
                }
                BedwarsMapData.TeamGenerator gen = new BedwarsMapData.TeamGenerator(new BedwarsMapData.TeamGeneratorData(team, clonesTeamSubGens));
                gen.getData().setLocation(dataPoint.getA().add(diff).toBukkitVector().toLocation(null));
                data.getLoadedGens().add(gen);
            } else if ("bed".equals(dataPoint.getC()[0])) {
                TeamColor color = TeamColor.valueOf(dataPoint.getC()[1]);
                int ord = (int) (Math.round(dataPoint.getB() / 4d) & 0xF);
                BlockFace direction = BlockFace.values()[ord];
                if (!data.getTeamInfos().containsKey(color)) {
                    data.getTeamInfos().put(color, new BedwarsMapData.TeamMapData());
                }
                data.getTeamInfos().get(color).setBed(dataPoint.getA().add(diff).toBukkitVector().toLocation(null));
                data.getTeamInfos().get(color).setBedDirection(direction);
            } else if ("spawn".equals(dataPoint.getC()[0])) {
                TeamColor color = TeamColor.valueOf(dataPoint.getC()[1]);
                if (!data.getTeamInfos().containsKey(color)) {
                    data.getTeamInfos().put(color, new BedwarsMapData.TeamMapData());
                }
                float yaw = dataPoint.getB() * 22.5f;
                Location loc = dataPoint.getA().add(diff).toBukkitVector().toLocation(null);
                loc.setPitch(0);
                loc.setYaw(yaw);
                data.getTeamInfos().get(color).setSpawnPoint(loc);
            } else if ("itemshop".equals(dataPoint.getC()[0])) {
                TeamColor color = TeamColor.valueOf(dataPoint.getC()[1]);
                if (!data.getTeamInfos().containsKey(color)) {
                    data.getTeamInfos().put(color, new BedwarsMapData.TeamMapData());
                }
                float yaw = dataPoint.getB() * 22.5f;
                Location loc = dataPoint.getA().add(diff).toBukkitVector().toLocation(null);
                loc.setPitch(0);
                loc.setYaw(yaw);
                data.getTeamInfos().get(color).setItemShop(loc);
            } else if ("teamshop".equals(dataPoint.getC()[0])) {
                TeamColor color = TeamColor.valueOf(dataPoint.getC()[1]);
                if (!data.getTeamInfos().containsKey(color)) {
                    data.getTeamInfos().put(color, new BedwarsMapData.TeamMapData());
                }
                float yaw = dataPoint.getB() * 22.5f;
                Location loc = dataPoint.getA().add(diff).toBukkitVector().toLocation(null);
                loc.setPitch(0);
                loc.setYaw(yaw);
                data.getTeamInfos().get(color).setTeamShop(loc);
            }
        }

        GravSerializer ser = new GravSerializer();
        data.serialize(ser);
        tell("&aParsed map successfully, saving to newMap.bwmap...");

        getGame().getDataFolder().mkdirs();
        new Thread(() -> {
            try {
                File output = new File(getGame().getDataFolder(), "newMap.bwmap");
                output.createNewFile();
                ser.writeToStream(new FileOutputStream(output), StandardCompressor.instance);
            } catch (IOException e) {
                e.printStackTrace();
            }
            tell("&aMap created!");
        }).start();
    }

    private static String formatJson(String in) {
        if (in.equals("{\"text\":\"\"}")) return null;
        return in.substring(19, in.length() - 14);
    }
}
