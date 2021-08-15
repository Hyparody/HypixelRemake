package net.hypixel.network.master.servermanager;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerInfo;

import java.util.concurrent.CompletableFuture;

@AllArgsConstructor
public class AwaitingServer {
    public ServerCreationSettings settings;
    public CompletableFuture<ServerInfo> future;
}
