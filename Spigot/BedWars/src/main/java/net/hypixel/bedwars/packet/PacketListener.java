package net.hypixel.bedwars.packet;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class PacketListener {

    public static PacketListener instance;
    public static final String KEY = "BIG_DONUTS";

    public PacketListener() {
        instance = this;
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription
    private void onJoin(PlayerJoinEvent event) {
        inject(event.getPlayer());
    }

    @EventSubscription
    private void onLeave(PlayerQuitEvent event) {
        unInject(event.getPlayer());
    }

    public static void inject(Player player) {

        CraftPlayer p = (CraftPlayer) player;
        UUID id = player.getUniqueId();
        p.getHandle().playerConnection.networkManager.channel.eventLoop().submit(() -> {

            //Remove if it already exists
            if (p.getHandle().playerConnection.networkManager.channel.pipeline().get(KEY) != null)
                p.getHandle().playerConnection.networkManager.channel.pipeline().remove(KEY);

            //Add listener
            p.getHandle().playerConnection.networkManager.channel.pipeline().addBefore("packet_handler", KEY, new ChannelDuplexHandler() {
                @Override
                public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
                    handle(msg, id);
                    super.channelRead(ctx, msg);
                }

                @Override
                public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
                    handle(msg, id);
                    super.write(ctx, msg, promise);
                }
            });
        });
    }

    public static void unInject(Player player) {
        CraftPlayer p = (CraftPlayer) player;

        p.getHandle().playerConnection.networkManager.channel.eventLoop().submit(() -> {
            if (p.getHandle().playerConnection.networkManager.channel.pipeline().get(KEY) != null)
                p.getHandle().playerConnection.networkManager.channel.pipeline().remove(KEY);
        });
    }

    public static void handle(Object o, UUID player) {
        if(WrappedPacket.REGISTRY.get(o.getClass()) == null)
            return;
        WrappedPacket wrapped = WrappedPacket.REGISTRY.get(o.getClass()).apply(o, player);
        EventSubscriptions.instance.publish(wrapped);
    }

    public static void init() {
        new PacketListener();
        WrappedPacket.init();
    }
}
