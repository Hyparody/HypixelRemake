package net.hypixel.gamemanager.cmd.map;

import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.creator.MapDataCreator;
import net.hypixel.gamemanager.map.creator.MapParser;
import net.hypixel.util.SchemUtil;
import net.ultragrav.asyncworld.AsyncWorld;
import net.ultragrav.asyncworld.SpigotAsyncWorld;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.command.platform.SpigotCommand;
import net.ultragrav.command.provider.impl.StringProvider;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.utils.CuboidRegion;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.function.Function;

public class CmdMapFinish<T extends MapData> extends SpigotCommand {
    private Function<String, MapParser<T>> parserConstructor;

    public CmdMapFinish(Function<String, MapParser<T>> parserConstructor) {
        this.parserConstructor = parserConstructor;

        addAlias("finish");

        parameterBuilder(StringProvider.getInstance()).name("name").varArg(true).build();
    }

    @Override
    protected void perform() {
        List<String> nameStrs = getArgument(0);

        String name = String.join(" ", nameStrs);

        MapDataCreator cr = CmdMapCreator.creator;
        if (cr == null) {
            tell("&cPlease use &e/mapdata creator&c first!");
            return;
        }

        new Thread(() -> {
            Location pos1 = cr.getPos1();
            Location pos2 = cr.getPos2();
            cr.finish();
            CmdMapCreator.creator = null;

            if (pos1 == null || pos2 == null) {
                World world = getSpigotPlayer().getWorld();
                pos1 = new Location(world, -250, 0, -250);
                pos2 = new Location(world, 250, 255, 250);
            }
            CuboidRegion reg = new CuboidRegion(pos1, pos2);
            AsyncWorld aw = new SpigotAsyncWorld(pos1.getWorld());
            Schematic schem = new Schematic(IntVector3D.ZERO, aw, reg);
            tell("&aShrinking schematic...");
            schem = SchemUtil.airShrink(schem);
            tell("&aCopied map! Parsing...");

            MapParser<T> parser = parserConstructor.apply(name);
            T data = parser.handle(schem);

            //Tell the use it's done parsing.
            tell("&aParsed map! Saving to map.map ...");

            GravSerializer serializer = new GravSerializer();
            data.serialize(serializer);

            //Save to file "map.map".
            File file = new File("map.map");
            //Use writeToStream to save to file.
            try {
                serializer.writeToStream(new FileOutputStream(file));
            } catch (IOException e) {
                e.printStackTrace();
            }

            //Tell the user it's done.
            tell("&aSaved map! Done!");
        }).start();

    }
}
