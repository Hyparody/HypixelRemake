package net.hypixel.proxy.player;

import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.player.HypixelPlayer;
import net.hypixel.proxy.HyProxy;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.ultragrav.serializer.JsonMeta;

import java.util.concurrent.CompletableFuture;

public class ProxyPlayer extends HypixelPlayer {
    private HyProxy parent;

    private ProxiedPlayer player;

    public ProxyPlayer(HyProxy parent, ProxiedPlayer player, JsonMeta data) {
        super(player.getUniqueId(), player.getName(), data);

        this.parent = parent;

        this.player = player;
    }

    public CompletableFuture<Void> sendToLobby(GameType type) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        parent.connection.controller.assignLobby(type).queue().thenAccept(srv -> {
            net.md_5.bungee.api.config.ServerInfo bungeeInfo = parent.getServerManager().getServer(srv.serverInfo);
            this.player.connect(bungeeInfo);
            future.complete(null);
        });
        return future;
    }
}
