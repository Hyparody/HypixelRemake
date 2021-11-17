package net.hypixel.network.master.goliath.cmd;

import net.hypixel.network.master.goliath.GoliathAccountManager;
import net.ultragrav.command.UltraCommand;

public class CmdGoliathAccount extends UltraCommand {
    public CmdGoliathAccount(GoliathAccountManager accountManager) {
        addAlias("account");

        addChildren(
                new CmdGoliathAccountCreate(accountManager)
        );
    }
}
