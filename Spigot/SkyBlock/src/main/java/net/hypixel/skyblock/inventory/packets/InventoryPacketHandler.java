package net.hypixel.skyblock.inventory.packets;

import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import net.hypixel.skyblock.SkyBlockPlayer;
import net.minecraft.server.v1_12_R1.PacketPlayInWindowClick;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;

public class InventoryPacketHandler extends ChannelDuplexHandler {
    public static void inject(SkyBlockPlayer player) {
        ChannelPipeline pipeline = ((CraftPlayer) player.getPlayer()).getHandle().playerConnection.networkManager.channel.pipeline();

        InventoryPacketHandler handler = pipeline.get(InventoryPacketHandler.class);
        if (handler != null) return; // Don't double inject!

        pipeline.addBefore("packet_handler", "sb_inv_handler", new InventoryPacketHandler());
    }

    public volatile SkyBlockPlayer sbpl;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        final Channel channel = ctx.channel();

        if (msg instanceof PacketPlayInWindowClick) {
            PacketPlayInWindowClick packet = (PacketPlayInWindowClick) msg;

            
        }

        super.channelRead(ctx, msg);
    }
}
