package net.hypixel.bedwars.commands.mapdata;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.map.AbstractGeneratorData;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.bedwars.map.BedwarsMapParser;
import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.util.collections.pairs.Triplet;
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
import net.ultragrav.utils.CuboidRegion;
import net.ultragrav.utils.IntVector3D;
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
        tell("&aCopied map! Parsing...");

        BedwarsMapData data = new BedwarsMapParser().handle(schem);
        data.setName(mapName);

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
