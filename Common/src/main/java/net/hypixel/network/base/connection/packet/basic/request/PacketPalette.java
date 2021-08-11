package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.connection.packet.Packet;
import net.ultragrav.serializer.Meta;

import java.util.Map;

public class PacketPalette extends Packet {
    public Map<String, Integer> ids;

    public PacketPalette(Map<String, Integer> ids) {
        this.ids = ids;
    }

    public PacketPalette(Meta meta) {
        this.ids = meta.get("ids");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("ids", ids);
        return meta;
    }
}
