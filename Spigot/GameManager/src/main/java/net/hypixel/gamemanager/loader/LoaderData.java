package net.hypixel.gamemanager.loader;

import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;

import java.util.UUID;

public class LoaderData implements GravSerializable {
    private static final byte FORMAT_VERSION = 1;

    // Game settings
    private String plugin;
    private String mode;
    private String map;

    // Server info
    private int server;
    private char subserver;

    // Private game TODO: Possibly allow making an existing, empty, game into a private game
    private boolean privGame;
    private UUID partyId;

    public static LoaderData deserialize(GravSerializer serializer) {
        byte formatVersion = serializer.readByte();

        LoaderData ret = new LoaderData();
        ret.plugin = serializer.readString();
        ret.mode = serializer.readString();
        ret.map = serializer.readString();
        ret.server = serializer.readInt();
        ret.subserver = (char) serializer.readShort();
        ret.privGame = serializer.readBoolean();
        if (ret.privGame) {
            ret.partyId = serializer.readUUID();
        }
        return ret;
    }

    @Override
    public void serialize(GravSerializer serializer) {
        serializer.writeByte(FORMAT_VERSION);
        serializer.writeString(plugin);
        serializer.writeString(mode);
        serializer.writeString(map);
        serializer.writeInt(server);
        serializer.writeShort((short) subserver);
        serializer.writeBoolean(privGame);
        if (privGame) {
            serializer.writeUUID(partyId);
        }
    }
}
