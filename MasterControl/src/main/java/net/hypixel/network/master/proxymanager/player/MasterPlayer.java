package net.hypixel.network.master.proxymanager.player;

import net.hypixel.network.base.game.GameState;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.group.IdentifiedQueuedGroup;
import net.hypixel.network.master.balance.group.QueuedGroup;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.RequestMaker;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.proxymanager.Proxy;
import net.hypixel.network.master.proxymanager.command.MasterPlayerSender;
import net.hypixel.network.packet.party.PartyPlayerInfo;
import net.hypixel.network.packet.proxy.request.RequestSendPlayerMessage;
import net.hypixel.player.BasePlayerInfo;
import net.hypixel.player.PermissionLevel;
import net.ultragrav.chat.components.Component;
import net.ultragrav.chat.components.TextComponent;
import net.ultragrav.chat.formatting.TextColor;
import net.ultragrav.serializer.JsonMeta;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public class MasterPlayer implements MasterPlayerSender {
    public final UUID id;
    public final String name;
    public final Proxy proxy;
    public final JsonMeta data;

    public final Set<RequestMaker> trackingUpdates = new HashSet<>();

    public MasterPlayer(UUID id, String name, Proxy proxy, JsonMeta data) {
        this.id = id;
        this.name = name;
        this.proxy = proxy;
        this.data = data;
    }

    public Server getServer() {
        return MasterControl.getInstance().proxyManager.playerManager.getPlayerServer(this);
    }

    public QueuedGroup getSoloQueuedGroup() {
        return new IdentifiedQueuedGroup(() -> Collections.singletonList(id), id);
    }

    public void send(Server server) {
        send(server, null);
    }

    public void send(Server server, Consumer<Boolean> result) {
        proxy.send(this, server, result);
    }

    @Override
    public Object getWrappedObject() {
        return this;
    }

    @Override
    public void sendMessage(Component component) {
        if (!(component instanceof TextComponent)) return;

        TextComponent text = (TextComponent) component;

        RequestSendPlayerMessage packet = new RequestSendPlayerMessage(id, text);
        proxy.getConnection().request(packet);
    }

    @Override
    public boolean hasPermission(String s) {
        return PermissionLevel.of(data.get("rank")).isOp();
    }

    @Override
    public UUID getUniqueId() {
        return id;
    }

    public Instance getLastMiniAssigned() {
        String last = data.get("priv.last_mini");
        if (last == null) return null; // Don't look up null server
        Integer gameNumber = data.get("priv.last_mini_game_num");
        Instance instance = MasterControl.getInstance().balanceManager.getInstance(last);
        if (instance == null) return null; // No last game
        if (instance.getGameState() != GameState.GAME) return null; // Don't rejoin into queueing / ended games.
        return instance.getGameNum() != gameNumber ? null : instance;
    }

    public void setLastMiniAssigned(Instance instance) {
        data.set("priv.last_mini", instance.getName());
        data.set("priv.last_mini_game_num", instance.getGameNum());
    }

    public GameType getLastLobby() {
        String lastGame = data.get("mostRecentGameType");
        return lastGame == null ? null : GameTypes.REGISTRY.get(lastGame);
    }

    public String getDisplayName() {
        PermissionLevel permissionLevel = PermissionLevel.of(data.get("rank"));
        String prefix = permissionLevel.getPrefix()
                .replaceAll("#m#", "&" + TextColor.valueOf(this.data.getOrDefault("monthlyRankColor", "GOLD")).getCode())
                .replaceAll("#p#", "&" + TextColor.valueOf(this.data.getOrDefault("rankPlusColor", "RED")).getCode());
        return prefix + name;
    }

    public BasePlayerInfo createInfo() {
        return new BasePlayerInfo(id, name, data);
    }
    public PartyPlayerInfo createPartyInfo() {
        return new PartyPlayerInfo(id, name, getDisplayName());
    }
}
