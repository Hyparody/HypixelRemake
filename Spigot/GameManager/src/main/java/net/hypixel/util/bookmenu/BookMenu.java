package net.hypixel.util.bookmenu;

import io.netty.buffer.Unpooled;
import net.hypixel.util.items.ItemBuilder;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import net.minecraft.server.v1_12_R1.*;
import net.ultragrav.chat.components.Component;
import net.ultragrav.chat.converters.BungeeTextConverter;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftMetaBook;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.util.ArrayList;
import java.util.List;

public class BookMenu {
    private final List<Component> pages = new ArrayList<>();

    public BookMenu addPage(Component component) {
        pages.add(component);
        return this;
    }

    public BookMenu open(Player player) {
        ItemStack book = new ItemBuilder(Material.WRITTEN_BOOK)
                .setName("&feaster egg.")
                .build();

        BookMeta meta = (BookMeta) book.getItemMeta();
        setText(meta);
        book.setItemMeta(meta);

        ItemStack inHand = player.getInventory().getItemInMainHand();
        player.getInventory().setItemInMainHand(book);
        EntityPlayer nmsPlayer = ((CraftPlayer) player).getHandle();

        //Send packet.
        PacketDataSerializer packetDataSerializer = new PacketDataSerializer(Unpooled.buffer());
        packetDataSerializer.a(EnumHand.MAIN_HAND);
        PacketPlayOutCustomPayload packet = new PacketPlayOutCustomPayload("MC|BOpen", packetDataSerializer);
        nmsPlayer.playerConnection.sendPacket(packet);

        //Set the item back.
        player.getInventory().setItemInMainHand(inHand);

        return this;
    }

    private void setText(BookMeta meta) {
        CraftMetaBook metaBook = (CraftMetaBook) meta;
        metaBook.pages.clear();
        for (Component page : pages) {
            metaBook.pages.add(convert(page));
        }
    }

    private IChatBaseComponent convert(Component component) {
        BaseComponent baseComponent = BungeeTextConverter.INSTANCE.convert(component);
        return IChatBaseComponent.ChatSerializer.a(ComponentSerializer.toString(baseComponent)); //I have no idea if this will work. TODO?
    }
}
