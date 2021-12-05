package net.hypixel.proxy.player;

import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.player.HypixelPlayer;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.proxy.HyProxy;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.ultragrav.chat.components.Component;
import net.ultragrav.chat.converters.BungeeConverter;
import net.ultragrav.command.wrapper.chat.TextUtil;
import net.ultragrav.serializer.JsonMeta;
import org.w3c.dom.Text;

import java.util.concurrent.CompletableFuture;

public class ProxyPlayer extends HypixelPlayer {
    private HyProxy parent;

    private ProxiedPlayer player;

    public ProxyPlayer(HyProxy parent, ProxiedPlayer player, JsonMeta data) {
        super(player.getUniqueId(), player.getName(), data);

        this.parent = parent;

        this.player = player;
    }

    public void sendMessage(String str) {
        sendMessage(TextUtil.comp(str));
    }
    public void sendMessage(Component comp) {
        player.sendMessage(BungeeConverter.INSTANCE.convert(comp));
    }

    public GameType getLastLobby() {
        String lastGame = getData().get("mostRecentGameType");
        return lastGame == null ? null : GameTypes.REGISTRY.get(lastGame);
    }

    public CompletableFuture<ServerInfo> assignLobby(GameType type) {
        CompletableFuture<ServerInfo> future = new CompletableFuture<>();
        parent.connection.controller.assignLobby(type).queue().thenAccept(srv -> {
            future.complete(srv.serverInfo);
        });
        return future;
    }

    public CompletableFuture<Boolean> sendToLobby(GameType type) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        assignLobby(type).thenAccept(info -> {
            if (info == null) {
                future.complete(false);
                return;
            }
            sendToServer(info);
            future.complete(true);
        });
        return future;
    }

    public CompletableFuture<Boolean> sendToServer(ServerInfo server) {
        CompletableFuture<Boolean> ret = new CompletableFuture<>();
        net.md_5.bungee.api.config.ServerInfo bungeeInfo = parent.getServerManager().getServer(server);
        this.player.connect(bungeeInfo, (success, error) -> ret.complete(success));
        return ret;
    }

    public void sendToLimbo() {
        sendMessage("&cYou were spawned in Limbo.");
        sendMessage("&b/limbo for more information.");

        player.connectToLimbo(null);
    }

    public void afk() {
        player.connectToLimbo(() -> sendToLobby(getLastLobby()));
        // TODO: Title/Subtitle
    }
}
