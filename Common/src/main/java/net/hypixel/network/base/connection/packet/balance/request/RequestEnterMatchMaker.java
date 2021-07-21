package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

/**
 * Usually sent from instance to master control (balance manager) requesting to enter the match maker
 */
public class RequestEnterMatchMaker extends ConnRequest  {
    private int capacity;
    private int currPlayers;
    private String mode;

    public RequestEnterMatchMaker(int capacity, int currPlayers, String mode) {
        this.capacity = capacity;
        this.currPlayers = currPlayers;
        this.mode = mode;
    }

    public RequestEnterMatchMaker(Meta meta) {
        this.capacity = meta.get("capacity");
        this.currPlayers = meta.get("players");
        this.mode = meta.get("mode");
    }

    public int getCapacity() {
        return capacity;
    }

    public int getCurrPlayers() {
        return currPlayers;
    }

    public String getMode() {
        return mode;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setCurrPlayers(int currPlayers) {
        this.currPlayers = currPlayers;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("capacity", capacity);
        meta.set("players", currPlayers);
        meta.set("mode", mode);
        return meta;
    }
}
