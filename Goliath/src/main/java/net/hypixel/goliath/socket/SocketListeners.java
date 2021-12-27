package net.hypixel.goliath.socket;

import io.socket.socketio.server.SocketIoSocket;
import net.hypixel.goliath.GoliathMain;
import net.hypixel.util.Pair;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SocketListeners {
    private static final ExecutorService executor = Executors.newFixedThreadPool(4);

    public static void attach(SocketIoSocket socket) {
        socket.on("trackPlayerData", objs2 -> {
            System.out.println("Track player data: " + Arrays.toString(objs2));
            String id = (String) objs2[0];
            UUID uuid = UUID.fromString(id);
            System.out.println("Valid UUID: " + uuid);

            PlayerDataTracking.instance.track(socket, uuid);
        });
        socket.on("untrackPlayerData", objs2 -> {
            System.out.println("Untrack player data: " + Arrays.toString(objs2));
            String id = (String) objs2[0];
            UUID uuid = UUID.fromString(id);

            PlayerDataTracking.instance.untrack(socket, uuid);
        });

        socket.on("getPlayerData", objs2 -> {
            String id = (String) objs2[0];
            UUID uuid = UUID.fromString(id);

            SocketIoSocket.ReceivedByLocalAcknowledgementCallback callback =
                    (SocketIoSocket.ReceivedByLocalAcknowledgementCallback) objs2[1];

            GoliathMain.instance.connection.controller.playerData(uuid, false)
                    .queue().thenAccept(res -> {
                        callback.sendAcknowledgement(new JSONObject(res.data.asMap()));
                    });
        });

        socket.on("searchPlayer", objs2 -> {
            if (objs2.length != 2) return;
            if (!(objs2[0] instanceof String)) return;

            String name = (String) objs2[0];
            SocketIoSocket.ReceivedByLocalAcknowledgementCallback callback =
                    (SocketIoSocket.ReceivedByLocalAcknowledgementCallback) objs2[1];

            GoliathMain.instance.connection.controller.searchPlayer(name)
                    .queue().thenAccept(res -> {
                        JSONArray ret = new JSONArray();
                        for (Pair<UUID, String> ent : res.getResult()) {
                            ret.put(new JSONObject()
                                    .put("_id", ent.getLeft().toString())
                                    .put("playername", ent.getRight()));
                        }
                        callback.sendAcknowledgement(ret);
                    });
        });
    }
}
