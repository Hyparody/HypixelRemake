package net.hypixel.goliath.socket;

import io.socket.socketio.server.SocketIoSocket;

import java.util.Arrays;
import java.util.UUID;

public class SocketListeners {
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
    }
}
