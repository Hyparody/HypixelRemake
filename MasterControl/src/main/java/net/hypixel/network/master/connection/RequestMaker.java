package net.hypixel.network.master.connection;

import net.hypixel.network.base.connection.ConnResponse;

public interface RequestMaker {
    ServerConnection getConnection();
    void respond(long requestId, ConnResponse response);

    String getName();
}
