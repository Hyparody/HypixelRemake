package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.connection.packet.Packet;
import net.ultragrav.serializer.JsonMeta;

import java.util.Map;

public class PacketPalette extends Packet {
    public Map<String, Integer> ids;

    public PacketPalette(Map<String, Integer> ids) {
        this.ids = ids;
    }

    public PacketPalette(JsonMeta meta) {
        this.ids = meta.get("ids");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("ids", ids);
        return meta;
    }
}
