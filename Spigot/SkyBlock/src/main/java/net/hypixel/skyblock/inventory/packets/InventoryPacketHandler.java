package net.hypixel.skyblock.inventory.packets;

import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import lombok.AllArgsConstructor;
import net.hypixel.skyblock.SkyBlockPlayer;
import net.minecraft.server.v1_12_R1.PacketPlayInCloseWindow;
import net.minecraft.server.v1_12_R1.PacketPlayInWindowClick;
import net.minecraft.server.v1_12_R1.PacketPlayOutTransaction;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;

@AllArgsConstructor
public class InventoryPacketHandler extends ChannelDuplexHandler {
    public static void inject(SkyBlockPlayer player) {
        ChannelPipeline pipeline = ((CraftPlayer) player.getPlayer()).getHandle().playerConnection.networkManager.channel.pipeline();

        InventoryPacketHandler handler = pipeline.get(InventoryPacketHandler.class);
        if (handler != null) return; // Don't double inject!

        pipeline.addBefore("packet_handler", "sb_inv_handler", new InventoryPacketHandler(player));
    }

    public volatile SkyBlockPlayer sbpl;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        final Channel channel = ctx.channel();

        if (msg instanceof PacketPlayInWindowClick) {
            PacketPlayInWindowClick packet = (PacketPlayInWindowClick) msg;

            // Pass the packet to ContainerView#clickWindow
            // We ignore the item parameter since the client and server windows should be synchronized
            // TODO: Compare item we expected with item the client stated and update window if necessary
            boolean shouldCancel = sbpl.clickWindow(packet.a(), packet.b(), packet.c(), packet.d(), packet.f());

            PacketPlayOutTransaction response;
            if (shouldCancel) {
                response = new PacketPlayOutTransaction(packet.a(), (short) 0, false); // TODO: Increment action number per-window
            } else {
                response = new PacketPlayOutTransaction(packet.a(), (short) 0, true); // TODO: Increment action number per-window
            }
            super.write(ctx, response, null); // TODO: Figure out what the channel promise is
        }

        if (msg instanceof PacketPlayInCloseWindow) {
            PacketPlayInCloseWindow packet = (PacketPlayInCloseWindow) msg;

            // TODO: Check window id using reflection???
            sbpl.closeContainer();
        }

        super.channelRead(ctx, msg);
    }
}
