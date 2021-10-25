package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.commands.InstanceCommand;
import net.hypixel.network.base.player.PermissionLevel;
import net.hypixel.util.items.NBTUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class SendNBTCommand extends InstanceCommand<BedwarsPlayer, Bedwars> {
    public SendNBTCommand(Bedwars parent) {
        super(parent);

        addAlias("sendnbt");
        setAllowConsole(false);
        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        Player sender = (Player)getPlayer().getWrappedObject();
        ItemStack item = sender.getInventory().getItemInMainHand();
        sender.sendMessage(NBTUtils.getString(item, "editItem"));
    }
}
