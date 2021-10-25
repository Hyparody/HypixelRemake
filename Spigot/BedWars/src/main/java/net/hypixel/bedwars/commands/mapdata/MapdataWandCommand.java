package net.hypixel.bedwars.commands.mapdata;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.commands.InstanceCommand;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class MapdataWandCommand extends InstanceCommand<BedwarsPlayer, Bedwars> {
    public MapdataWandCommand(Bedwars bedwars) {
        super(bedwars);

        addAlias("wand");

        setAllowConsole(false);
    }

    @Override
    protected void perform() {
        Player player = (Player) getPlayer().getWrappedObject();
        player.getInventory().setItem(0, new ItemStack(Material.WOOD_SPADE));
    }
}
