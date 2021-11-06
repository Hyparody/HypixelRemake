package net.hypixel.goliath;

import net.hypixel.network.AbstractMasterConnectionManager;
import net.hypixel.network.base.connection.ConnRequest;

import java.util.function.Function;

public class GoliathMasterConnection extends AbstractMasterConnectionManager<GoliathConnClient> {
    public GoliathMasterConnection() {
        super(GoliathConnClient::new);
    }

    @Override
    public void onConnect() {

    }
}
