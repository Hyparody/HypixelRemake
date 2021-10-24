package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.commands.InstanceCommand;
import net.ultragrav.command.Parameter;
import net.ultragrav.command.provider.impl.StringProvider;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class TpWorldCommand extends InstanceCommand<BedwarsPlayer, Bedwars> {
    public TpWorldCommand(Bedwars game) {
        super(game);
        addAlias("tpworld");
        addParameter(Parameter.builder(StringProvider.getInstance()).name("world").build());
    }

    @Override
    protected void perform() {
        super.perform();

        World world = Bukkit.getWorld((String) getArgument(0));
        if(world == null) {
            tell("cant");
            return;
        }
        Location loc = getSpigotPlayer().getLocation();
        loc.setWorld(world);
        getSpigotPlayer().teleport(loc);
    }
}
