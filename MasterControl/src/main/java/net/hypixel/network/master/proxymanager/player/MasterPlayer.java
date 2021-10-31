package net.hypixel.network.master.proxymanager.player;

import net.hypixel.network.base.connection.packet.proxy.request.RequestGetPlayerServer;
import net.hypixel.network.base.connection.packet.proxy.request.RequestSendPlayerMessage;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.group.IdentifiedQueuedGroup;
import net.hypixel.network.master.balance.group.QueuedGroup;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.command.MasterCommandSender;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.proxymanager.Proxy;
import net.ultragrav.chat.components.Component;
import net.ultragrav.chat.components.TextComponent;
import net.ultragrav.serializer.JsonMeta;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class MasterPlayer implements MasterCommandSender {
    public final UUID id;
    public final String name;
    public final Proxy proxy;
    public final JsonMeta data;

    public final Set<Server> trackingUpdates = new HashSet<>();

    public MasterPlayer(UUID id, String name, Proxy proxy, JsonMeta data) {
        this.id = id;
        this.name = name;
        this.proxy = proxy;
        this.data = data;
    }

    public CompletableFuture<Instance> getServer() {
        CompletableFuture<Instance> future = new CompletableFuture<>();
        proxy.getConnection().request(new RequestGetPlayerServer(id, (s) -> future.complete(MasterControl.getInstance().balanceManager.getInstance(s))));
        return future;
    }

    public QueuedGroup getSoloQueuedGroup() {
        return new IdentifiedQueuedGroup(() -> Collections.singletonList(id), id);
    }

    public void send(Instance server) {
        send(server, null);
    }

    public void send(Instance server, Consumer<Boolean> result) {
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

        //TODO make Component either JsonMeta or Meta serializable.
        RequestSendPlayerMessage packet = new RequestSendPlayerMessage(id, text.getText());
        proxy.getConnection().request(packet);
    }

    @Override
    public boolean hasPermission(String s) {
        return false;
    }

    @Override
    public UUID getUniqueId() {
        return null;
    }
}
