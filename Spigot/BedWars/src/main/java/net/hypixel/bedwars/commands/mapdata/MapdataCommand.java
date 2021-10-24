package net.hypixel.bedwars.commands.mapdata;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.gamemanager.map.creator.MapDataCreator;
import net.hypixel.util.commands.InstanceCommand;
import net.hypixel.network.base.player.PermissionLevel;

public class MapdataCommand extends InstanceCommand<BedwarsPlayer, Bedwars> {
    public static MapDataCreator creator;

    public MapdataCommand(Bedwars parent) {
        super(parent);
        this.addAlias("mapdata");
        this.setAllowConsole(false);
        this.setPermissionLevel(PermissionLevel.ADMIN);

        this.addChildren(
                new MapdataWandCommand(parent),
                new MapdataCreateCommand(parent)
        );
    }

    @Override
    protected void perform() {
        if (creator == null) {
            creator = new MapDataCreator();
            tell("Initialized MapData creation");
        } else {
            creator.finish();
            creator = null;
            tell("Cancelled MapData creation");
        }
    }
}
