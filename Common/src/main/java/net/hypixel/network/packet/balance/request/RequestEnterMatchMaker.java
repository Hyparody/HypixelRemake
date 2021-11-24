package net.hypixel.network.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

/**
 * Usually sent from instance to master control (balance manager) requesting to enter the match maker
 */
@PacketInfo(name = "match_maker_enter")
public class RequestEnterMatchMaker extends ConnRequest  {
    private int capacity;
    private int currPlayers;

    public RequestEnterMatchMaker(int capacity, int currPlayers) {
        this.capacity = capacity;
        this.currPlayers = currPlayers;
    }

    public RequestEnterMatchMaker(JsonMeta meta) {
        this.capacity = meta.get("capacity");
        this.currPlayers = meta.get("players");
    }

    public int getCapacity() {
        return capacity;
    }

    public int getCurrPlayers() {
        return currPlayers;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setCurrPlayers(int currPlayers) {
        this.currPlayers = currPlayers;
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("capacity", capacity);
        meta.set("players", currPlayers);
        return meta;
    }
}
