package net.hypixel.network.base.connection.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestCreateParty extends ConnRequest {
    public UUID initialPlayer;
    public UUID initialInvite;

    @Override
    public Meta getData() {
        return null;
    }
}
