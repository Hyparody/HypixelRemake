package net.hypixel.network.master.connection;

import net.hypixel.network.base.ServerInfo;

public interface Server {
    ServerConnection getConnection();
    ServerInfo getServerInfo();
}
