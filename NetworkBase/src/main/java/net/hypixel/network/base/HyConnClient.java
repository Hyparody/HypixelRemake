package net.hypixel.network.base;

import net.hypixel.network.util.SecuredTCPClient;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;

public class HyConnClient extends SecuredTCPClient {

    public HyConnClient(String addr, int port) throws Exception {
        super(addr, port); //Connects and encrypts
    }

    public void update() {
        Meta m;
        while((m = getConnection().next(false)) != null) {
            if(m.get("type").equals("response")) {
                long reqId = m.get("req_id");
                GravSerializer data = m.get("data");
                ConnResponse response = new ConnResponse(reqId, data);
            } else if(m.get("type").equals("request")) {
                //TODO
            }
        }
    }
}
