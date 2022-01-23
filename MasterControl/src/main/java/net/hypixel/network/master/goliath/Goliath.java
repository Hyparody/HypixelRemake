package net.hypixel.network.master.goliath;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.master.connection.RequestMaker;
import net.hypixel.network.master.connection.ServerConnection;

@AllArgsConstructor
public class Goliath implements RequestMaker {
    public ServerConnection connection;

    @Override
    public ServerConnection getConnection() {
        return connection;
    }

    public void respond(long requestId, ConnResponse response) {
        getConnection().respond(requestId, response);
    }

    @Override
    public String getName() {
        return "goliath";
    }
}
