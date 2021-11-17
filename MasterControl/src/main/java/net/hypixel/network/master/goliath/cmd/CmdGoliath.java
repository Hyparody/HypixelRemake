package net.hypixel.network.master.goliath.cmd;

import net.hypixel.network.master.goliath.MasterGoliathManager;
import net.ultragrav.command.UltraCommand;

public class CmdGoliath extends UltraCommand {
    public CmdGoliath(MasterGoliathManager parent) {
        addAlias("goliath");

        addChildren(
                new CmdGoliathAccount(parent.accountManager)
        );
    }
}
