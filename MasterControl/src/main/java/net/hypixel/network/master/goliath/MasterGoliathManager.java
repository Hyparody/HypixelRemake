package net.hypixel.network.master.goliath;

import net.hypixel.goliath.GoliathAccount;
import net.hypixel.network.base.connection.packet.goliath.request.RequestGoliathLogin;
import net.hypixel.network.base.connection.packet.goliath.request.RequestIdentifyGoliath;
import net.hypixel.network.base.connection.packet.goliath.response.ResponseGoliathLogin;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.goliath.cmd.CmdGoliath;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class MasterGoliathManager {
    private Logger logger = LoggerFactory.getLogger("MasterProxyManager");

    public final GoliathAccountManager accountManager = new GoliathAccountManager();

    private List<Goliath> goliaths = new ArrayList<>();

    public MasterGoliathManager() {
        MasterRequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, MasterGoliathManager.class);
        accountManager.loadAccounts();

        new CmdGoliath(this).register();
    }

    @MasterRequestSubscription
    private void onIdentify(ServerConnection connection, RequestIdentifyGoliath request) {
        Goliath goliath = new Goliath(connection);
        connection.parent = goliath;
        logger.info("Received Goliath identification");

        goliaths.add(goliath);
    }

    @MasterRequestSubscription
    private void onLogin(Goliath goliath, RequestGoliathLogin login) {
        String username = login.getUsername();
        String password = login.getPassword();

        if (!accountManager.login(username, password)) {
            ResponseGoliathLogin response = new ResponseGoliathLogin(false, null);
            goliath.respond(login.reqId, response);
            return;
        }

        GoliathAccount account = accountManager.getAccount(username);
        if (account == null) {
            ResponseGoliathLogin response = new ResponseGoliathLogin(false, null);
            goliath.respond(login.reqId, response);
            return;
        }

        ResponseGoliathLogin response = new ResponseGoliathLogin(true, account);
        goliath.respond(login.reqId, response);
    }
}
