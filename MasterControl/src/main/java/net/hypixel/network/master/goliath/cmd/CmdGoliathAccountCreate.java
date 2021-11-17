package net.hypixel.network.master.goliath.cmd;

import net.hypixel.goliath.GoliathAccount;
import net.hypixel.network.master.goliath.GoliathAccountManager;
import net.hypixel.network.master.goliath.MasterGoliathManager;
import net.ultragrav.command.UltraCommand;
import net.ultragrav.command.provider.impl.StringProvider;

public class CmdGoliathAccountCreate extends UltraCommand {
    private GoliathAccountManager accountManager;

    public CmdGoliathAccountCreate(GoliathAccountManager accountManager) {
        this.accountManager = accountManager;

        addAlias("create");

        parameterBuilder(StringProvider.getInstance()).name("username").build();
        parameterBuilder(StringProvider.getInstance()).name("password").build();
    }

    @Override
    protected void perform() {
        String username = getArgument(0);
        String password = getArgument(1);

        GoliathAccount account = new GoliathAccount(username, password);
        if (accountManager.register(account)) {
            tell("Success!");
        } else {
            tell("An account with that username already exists!");
        }
    }
}
