package net.hypixel.network.packet.basic.request;

import net.hypixel.network.packet.Packet;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.Map;

@PacketInfo(name = "packet_palette")
public class PacketPalette extends Packet {
    public Map<String, Integer> ids;

    public PacketPalette(Map<String, Integer> ids) {
        this.ids = ids;
    }

    public PacketPalette(JsonMeta meta) {
        this.ids = meta.getMap("ids");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("ids", ids);
        return meta;
    }
}
