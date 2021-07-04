//package net.hypixel.network.base.connection.packet.party.request;
//
//import net.hypixel.network.base.connection.ConnRequest;
//import net.ultragrav.serializer.Meta;
//
//import java.util.UUID;
//
///**
// * Possibly unused...
// */
//public class RequestNotifyPartyUpdate extends ConnRequest {
//    public PartyUpdateType type;
//    public UUID player;
//    public String playerName;
//
//    public RequestNotifyPartyUpdate(PartyUpdateType type, UUID player, String playerName) {
//        this.type = type;
//        this.player = player;
//        this.playerName = playerName;
//    }
//
//    public RequestNotifyPartyUpdate(Meta meta) {
//        this.type = meta.get("type");
//        this.player = meta.get("player");
//        this.playerName = meta.get("player_name");
//    }
//
//    @Override
//    public Meta getData() {
//        Meta meta = new Meta();
//        meta.set("type", type);
//        meta.set("player", player);
//        meta.set("player_name", playerName);
//        return meta;
//    }
//
//    public enum PartyUpdateType {
//        PLAYER_JOIN, PLAYER_LEAVE, PLAYER_LOGOUT, PARTY_DISBAND;
//    }
//}
